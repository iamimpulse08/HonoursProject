package S3112824;

import static S3112824.UtilityMethods.createDirectoryFromPath;
import static S3112824.UtilityMethods.checkFileExists;
import static S3112824.UtilityMethods.appendPrefixToString;
import static S3112824.UtilityMethods.createDirectoryFromString;

import S3112824.BenchmarkType.BenchmarkType;

import S3112824.BenchmarkType.classregistry.ClassDescriptor;
import S3112824.BenchmarkType.classregistry.ClassRegistry;
import S3112824.model.joularJX.models.BenchmarkParameters;
import S3112824.model.joularJX.models.JMHMethodResult;
import S3112824.parents.JMHBenchmark;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import com.sampullara.cli.Args;
import com.sampullara.cli.Argument;
import org.openjdk.jmh.results.BenchmarkResult;
import org.openjdk.jmh.results.IterationResult;
import org.openjdk.jmh.results.RunResult;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;
import org.openjdk.jmh.runner.options.TimeValue;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Pattern;

/**
 * This class should definitely be used by an outsider to run benchmarks X number of times and aggregate the results inbetween.
 *
 *
 * ^ Make use of CLI parser to take args, parse in main,
 * break up operations into methods for each benchmark run,
 * would give the opportunity to de-duplicate JFR runs if I use timestamp for each iteration.
 */
public class BenchmarkCore {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm-ss");
    static String timestamp = TIME_FORMATTER.format(LocalDateTime.now()); // grab the current time-stamp before the recordings start to group results.

        // POWER MONITOR VARIABLES
    static String powerMonitorLocation = "jars"+ File.separator + "jpowermonitor-1.2.2-all.jar"; // the last version of jPM that works.
    static String newPowerMonitorLocation = "jars" + File.separator + "jpowermonitor-1.2.2-SNAPSHOT-all.jar";
    static final String powerMonitorOutputDir = "results" + File.separator + "jpowermonitor" + File.separator;
    static String powerOutputDir = powerMonitorOutputDir + timestamp; // create the directory for the power monitor results.

    // JOULARJX VARIABLES
    static String joularJXLocation = "jars" + File.separator + "joularjx" + File.separator + "joularjx-3.1.0.jar";
    static String newJoularJXLocation = "jars" + File.separator + "joularjx" + File.separator + "joularjx-3.1.1.jar";
    static String joularJXConfigLocation = "jars" + File.separator + "joularjx" + File.separator + "config.properties";
    static final String joularJXOutputDir = "results" + File.separator + "joularJX" + File.separator;
    static String joularJXTimestampedDir = joularJXOutputDir + timestamp;

    // JHM VARIABLES
    static final String baseJmhOutputDir = "results" + File.separator + "jmh" + File.separator + timestamp;
    static String jmhOutputDir = baseJmhOutputDir;

    // FLIGHT RECORDER VARIABLES
    static final String FlightRecorderOutputPath = "results" + File.separator +"jfr" + File.separator;
    static String flightRecorderOutputDir = FlightRecorderOutputPath + timestamp;;

    @Argument(alias = "r", description = "Number of times to run the benchmark.")
    private static Integer numberOfRuns = 1;

    @Argument(alias = "sn", description = "The name of the open source software: GUAVA, COMMONS, BASE, etc")
    private static String softwareName = "COMMONS"; // TODO : Refactor aggregator to comply with this.

    @Argument(alias = "ct", description = "The name of the collection type to test: SETS, MAPS, ALL, etc")
    private static String collectionType = "ALL";

    @Argument(alias = "cst", description = "The name of the collection sub-type you wish to test: ORDERED, UNORDERED, ALL, etc")
    private static String collectionSubType = "ALL";

    @Argument(alias = "mi", description = "Number of iterations to perform per 'run'")
    private static Integer measurementIterations = 5; // 100, 50, 25, 15, 10

    @Argument(alias = "pw", description = "Disable warmup?")
    private static Boolean disableWarmup = false;
    /**
     * Warmup iterations allow the JVM to get to a stable state before measuring throughput, which is important for accurate measurements from JMH; little can be done about the JoularJX impact.
     */
    @Argument(alias = "wi", description = "How many iterations to warmup per run?")
    private static Integer warmupIterations = 1;

    @Argument(alias = "mt", description = "How long to measure per iteration (s)")
    private static Integer measurementTime = 10;

    /**
     *  The number of variations of the same benchmark are to be run in sequence, for example, a single benchmark will fork X times, which runs Y warmup iterations then Z benchmark iterations.
     */
    @Argument(alias = "f", description = "The number of JVM forks to spawn per benchmark run (?)")
    private static Integer forks = 50; // 50, 75, 100, 125, 150
    /**
     * Should give the JVM time to warmup (?), default to 0
     */
    @Argument(alias = "wt", description = "How long to warmup per iteration (s). Untested, but I theorise it is better to warmup for longer on less iterations")
    private static Integer warmupTime = 5;

    @Argument(alias = "numOfThreads", description = "The number of threads for the software to use.")
    private static Integer numberOfThreads = 14; // leave one core open (?)

    @Argument(alias = "oJMH", description = "Whether JMH's output should be put into a JSON file at the end of completing a run.")
    private static Boolean outputJmhResults = true;

    @Argument(alias = "pJFR", description = "Whether JFR should record during these benchmarks")
    private static Boolean profileJFR = false;

    // TODO : Windows no longer supported.
    @Argument(alias = "windows", description = "Whether using windows, or Linux (default)")
    private static Boolean usingWindows = false;

    @Argument(alias = "jit", description = "Whether to disable JIT compilation")
    private static Boolean disableJit = false;

    @Argument(alias = "name", required = true)
    private static String benchmarkName = "default-benchmark-name";

    @Argument(alias = "jitOptions")
    private static boolean jitOptions = false;

    private final ClassRegistry classRegistry;

    BenchmarkCore(ClassRegistry classRegistry) {
        this.classRegistry = classRegistry;
    }

    public static void main(String[] args ) {
        List<String> unparsed = Args.parseOrExit(BenchmarkCore.class, args);

        BenchmarkType benchmarkType = new BenchmarkType(softwareName, collectionType, collectionSubType);
        ClassRegistry classRegistry = new ClassRegistry(benchmarkType);
        BenchmarkCore benchmarkCore = new BenchmarkCore(classRegistry);
        try {
            benchmarkCore.run();
        }
        catch (RunnerException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void run() throws RunnerException, IOException {
        System.out.println("Benchmark-Core: Found " + classRegistry.getBenchmarkClasses().size() + " benchmarks to run.");
        for (Class<?> benchmark : classRegistry.getBenchmarkClasses()) {
            multipleIterationJMHBenchmark(benchmark, numberOfRuns);
        }
        // insert a ProcessBuilder command to run python directly from here (?)

        // group and write aggregates
        // TODO : collapse the multiple files (current) for "all" and "app" into totals where the duplicates are not recalculated. (?)
        // Alternatively, just use totals from each benchmark iteration (?)

        Aggregator aggregator = new Aggregator();
        String aggregatorDir = Paths.get(aggregator.getOutputDirectory()).toString();
        aggregator.setAndWriteDatapointsForEachRun(aggregatorDir, timestamp);
    }

    private void createDirectoriesFromArray(String[] directories) throws IOException {
        for (String directory : directories) {
            createDirectoryFromString(directory);
        }
    }

    /**
     * This method outputs a path of something similar to "results/jfr/<timestamp>/Map/ImmutableMap/Guava/run-0".
     * This is done by retrieving a path/string of inputDir, benchmarkInfo, runIteration
     * @param benchmarkClass
     * @param inputDir
     * @param runIteration
     * @return
     */
    private String getNewFilePath(Class<?> benchmarkClass, String inputDir, int runIteration, String className) {
        ClassDescriptor classDescriptor = classRegistry.getDescriptorFromClass(benchmarkClass);

        Path path = Paths.get(
                inputDir,
                classDescriptor.collectionType().spelling,
                "subtype",
                className,
                classDescriptor.software().spelling,
                "run-"+runIteration
        );

        return path.toString();
    }

    void multipleIterationJMHBenchmark(Class<?> benchmarkClass, int numberOfRuns) throws RunnerException, IOException {
        // create the initial directory structure, root/results/
        createDirectoryFromPath(Paths.get("results"));
        String localFlightRecorderOutputDir;
        String localPowerMonitorOutputDir;
        String localJmhDir;
        String localJoularJXOutputDir;
        String[] parts = benchmarkClass.toString().split("\\.");
        String className = parts[parts.length - 1]; // i think this is the same as the simple name tbh.
        className = className.replace("_", "-");


        for (int i = 0; i < numberOfRuns; i++) {
            List<String> localDirectories = List.of(

                    localPowerMonitorOutputDir = getNewFilePath(benchmarkClass, powerOutputDir, i, className),
                    localFlightRecorderOutputDir = getNewFilePath(benchmarkClass, flightRecorderOutputDir, i, className),
                    localJmhDir = getNewFilePath(benchmarkClass, baseJmhOutputDir, i, className), // update the value of localJmhDir
                    localJoularJXOutputDir = getNewFilePath(benchmarkClass, joularJXTimestampedDir, i, className)
            );
            // create a local directory for each run, e.g. root/results/jfr/<timestamp>/<run-{i}>.
            createDirectoriesFromArray(
                    localDirectories.toArray(String[]::new)
            );

            String localTimestamp = TIME_FORMATTER.format(LocalDateTime.now()); // update the timestamp for the current run.


            // determine whether to use Windows Power Monitor, or JoularJX. (windows vs linux)
            if (!usingWindows) {
                localPowerMonitorOutputDir = localJoularJXOutputDir;
            }
            String[] jvmArgsArray = configureJmhRecordingOptions(localFlightRecorderOutputDir, localPowerMonitorOutputDir, i); // sets flight recorders output to root/results/jfr/<timestamp>/<run-{i}/output.jfr


            // TODO add "-Djpowermonitor.csv.results.directory=" + powerOutputDir,"
            Options runnerOptions = new OptionsBuilder()
                    .jvmArgs(jvmArgsArray)
                    // .include is a Regex expression and so matches any class annotated with @Benchmark
                    // the following pattern escapes any class which does not meet the naming convention of "S3112824.commons.decoratorDefault.Commons_Decorated.<METHOD_NAME>
                    .include("^" + Pattern.quote(benchmarkClass.getName()) + "\\..*")
                    // NUMBER OF FORKS, MINIMUM SHOULD BE 1, DOUBLES THE RUN-TIME, NOT SURE WHAT ELSE IT DOES YET.
                    .forks(forks)
                    // HOW MANY TIMES TO WARM UP BEFORE MEASURING. (Always 0 for me)
                    .warmupIterations(warmupIterations)
                    .warmupTime(TimeValue.seconds(warmupTime))
                    // HOW MANY TIMES TO MEASURE - A GOOD BASIS IS PROBABLY 4 MINUTES, SO 8 ITERATIONS, PROBABLY NEED TO SEE IF THIS IS TOO HIGH.
                    .measurementIterations(measurementIterations)
                    .measurementTime(TimeValue.seconds(measurementTime))
                    // HOW MANY THREADS TO MEASURE - IMPACTS THE ENERGY MEASUREMENT, AS THE TOTAL ENERGY COLLECTION RESULT / NUM OF THREADS.
                    .threads(numberOfThreads)
                    .result(Paths.get(localJmhDir, appendPrefixToString("result.json", localTimestamp)).toString())
                    /* adding threads seems to "normalise" energy consumption,
                       e.g. I believe that jPowerMonitor uses a per-thread energy reading,
                       e.g. energy consumed / threads (?) - as does JFR,
                       it seems to really like when I use all the threads, as 90.75% of all samples collected are from writeValuesAsBytes.*/
                    .build();
            // Guava Collections: https://github.com/google/guava/tree/master/guava/src/com/google/common/collect


            BenchmarkParameters benchmarkParameters = setupBenchmarkParameters(benchmarkClass, jvmArgsArray, i, localTimestamp);

            Collection<RunResult> benchmarkResults = new Runner(runnerOptions).run();

            try {
                // should the benchmark get cancelled, the parameters should be written to local JMH directory, stopping
                // appearances of results under aggregator without successful aggregation, or power results.

                writeBenchmarkParametersToFile(benchmarkParameters, Paths.get(localJmhDir), className);
            } catch (IOException e) {
                e.printStackTrace();
            }

            // initialise JMH Benchmark results for the class that was benchmarked.
            benchmarkParameters.setAllJMHResults(benchmarkResults);

            try {
                // construct JMH results from the collection provided by JMH runner, and write them to file.
                List<JMHMethodResult> jmhResults = constructJMHResults(benchmarkResults, benchmarkClass, benchmarkParameters);

                final Path jmhResultsOutputDir = Paths.get("results", "aggregator", timestamp, "JMH-Results");
                createDirectoryFromPath(jmhResultsOutputDir);

                writeJMHResultsToFile(jmhResults,  jmhResultsOutputDir, className, benchmarkParameters.getBenchmarkName());
                writeBenchmarkParametersToFile(benchmarkParameters, jmhResultsOutputDir, className);
            }
            catch (Exception e) {
                e.printStackTrace();
            }


            System.out.println("Benchmark run: " + i + " complete.");
            //Commons Collections: https://github.com/apache/commons-collections
            // ECLIPSE COLLECTIONS: https://github.com/eclipse-collections/eclipse-collections
        }
        // TODO : After running the specified test, aggregate all results.
        // immediately writes aggregated results to the output directory.
    }

    private BenchmarkParameters setupBenchmarkParameters(Class<?> benchmarkClass, String[] jvmArgsArray, int i, String localTimestamp) {
        // set all relevant parameters before benchmark.
        ClassDescriptor classDescriptor = classRegistry.getDescriptorFromClass(benchmarkClass);

        BenchmarkParameters benchmarkParameters = new BenchmarkParameters();
        benchmarkParameters.setBenchmarkName(benchmarkName);
        benchmarkParameters.setBenchmarkDescription(classRegistry.getDescriptorFromClass(benchmarkClass).description());
        benchmarkParameters.setDatasetName("Self-generated data of persons");
        benchmarkParameters.setTimestamp(timestamp);
        benchmarkParameters.setBenchmarkClass(benchmarkClass);
        benchmarkParameters.setJvmArgs(Arrays.toString(jvmArgsArray));
        benchmarkParameters.setRunCount(i);
        benchmarkParameters.setJmhResultSubTimestamp(localTimestamp);
        benchmarkParameters.setOperationsPerInvocation(JMHBenchmark.operationsPerInvocation);
        benchmarkParameters.setDatasetSize(JMHBenchmark.datasetSize);
        benchmarkParameters.setForks(forks);
        benchmarkParameters.setWarmupIterations(warmupIterations);
        benchmarkParameters.setWarmupTime(warmupTime);
        benchmarkParameters.setMeasurementIterations(measurementIterations);
        benchmarkParameters.setMeasurementTime(measurementTime);
        benchmarkParameters.setThreads(numberOfThreads);
        benchmarkParameters.setMode("Single-shot");
        benchmarkParameters.setTimeUnit("Milliseconds");
        benchmarkParameters.setWarmupPerformed(!disableWarmup);
        benchmarkParameters.setJitEnabled(!disableJit);
        return benchmarkParameters;
    }

    void writeJMHResultsToFile(List<JMHMethodResult> jmhResults, Path outputDirectory, final String className, final String benchmarkName) throws IOException {
        CsvMapper csvMapper = new CsvMapper();
        CsvSchema csvSchema = csvMapper.schemaFor(JMHMethodResult.class).withHeader();


        // again the class name contains _, and so cannot be used when separating components from the file name into various subsets.
        Path fileWithAppendedName = Path.of(outputDirectory.toString(),
                benchmarkName + "_"
                + className + "_"
                + "jmh-benchmark-results"
                + ".csv");
        File outputFile = new File(String.valueOf(fileWithAppendedName));

        csvMapper.writer(csvSchema).writeValues(outputFile).writeAll(jmhResults);
        System.out.println("Wrote JMH results to file: " + outputFile.getAbsolutePath());
    }

    List<JMHMethodResult> constructJMHResults(Collection<RunResult> allJMHResults, Class<?> benchmarkClass, BenchmarkParameters benchmarkParameters) {
        List<JMHMethodResult> jmhResultList = new ArrayList<>();

        // each RunResult is a fork of the benchmark class.
        for (RunResult runResult : allJMHResults) {
            System.out.println("Run result size: " + runResult.getBenchmarkResults().size());
            // each benchmark is a method.
            for (BenchmarkResult benchmarkResult : runResult.getBenchmarkResults()) {

                // TODO: Should refactor this SO that the map is a separate object which JMHResult has reference to (?)
                String label = benchmarkResult.getPrimaryResult().getLabel();
                long startTime = benchmarkResult.getMetadata().getStartTime();
                long stopTime = benchmarkResult.getMetadata().getStopTime();

                long methodIterationDurationMillis = stopTime - startTime;
                String measurementUnit = benchmarkResult.getPrimaryResult().getScoreUnit();

                for (IterationResult result : benchmarkResult.getIterationResults()) {
                    double primaryScoreDouble = result.getPrimaryResult().getScore();

                    JMHMethodResult jmhMethodResult = new JMHMethodResult(benchmarkClass.getSimpleName(), label, primaryScoreDouble, benchmarkParameters);
                    jmhMethodResult.setMethodStartTime(startTime);
                    jmhMethodResult.setMethodEndTime(stopTime);
                    jmhMethodResult.setMethodDurationMillis(methodIterationDurationMillis);
                    jmhMethodResult.setMeasurementUnit(measurementUnit);

                    // add the created result to a list to be written to file.
                    jmhResultList.add(jmhMethodResult);
                }
            }
        }
        System.out.println(jmhResultList.size() + " JMH results constructed." + " From " + allJMHResults.size() + " benchmark runs.");
        return jmhResultList;
    }

    private static Map<String, List<Double>> gatherNameOperationScores(final BenchmarkResult benchmarkResult, final String label) {
        Map<String, List<Double>> methodToOperationScore = new HashMap<>();


        List<Double> operationsPerMs = new ArrayList<>();
        // each iteration result is a measurement iteration, which has many operations (based on opsPerInvocation).

        methodToOperationScore.put(label, operationsPerMs);
        return methodToOperationScore;
    }

    void writeBenchmarkParametersToFile(final BenchmarkParameters benchmarkParameters, final Path outputDirectory, final String className) throws IOException {

        // at this point I really should just have a writer for these within utility.
        CsvMapper csvMapper = new CsvMapper();
        CsvSchema csvSchema = csvMapper.schemaFor(BenchmarkParameters.class).withHeader();
        ObjectWriter writer = csvMapper.writer(csvSchema);

        Path appendedDirectory = Paths.get(outputDirectory.toString(),
                benchmarkParameters.getBenchmarkName() + "_"
                        + className + "_"
                        + "parameters" + "_" + benchmarkParameters.getJmhResultSubTimestamp() + ".csv");

        File outputFile = new File(String.valueOf(appendedDirectory));

        writer.writeValue(outputFile, benchmarkParameters);
        System.out.println("Wrote benchmark parameters to file: " + outputFile.getAbsolutePath());
    }

    /**
     * This method takes the required parameters and adds additional information to the JVM args passed into the JMH Runner.
     * It first replaces the settings location string "#PROFILESETTINGSLOCATION#" with the appropriate Path to the .jfc settings configuration,
     * or sets the default profiling configuration to that of "profile".
     * <p>
     * Java Flight Recording is not guarenteed as it depends upon the "profileJFR" field being "true", otherwise it constructs
     * a default JVM list of strings containing only the Java Agent Jar location for jPowerMonitor, and then appends the output directory for those results,
     * finally converting the list of strings to a String array to be used by the Options object.
     * @param flightRecorderOutputDir
     * @param powerMonitorOutputDir
     * @param timestamp
     * @return
     */
    private static String[] configureJmhRecordingOptions(String flightRecorderOutputDir, String powerMonitorOutputDir, int timestamp) {
        Path settingsPath = Paths.get("JFR-settings.jfc");

        String settingArg = "settings=#PROFILESETTINGSLOCATION#"; // thank you to Gin/sb for teaching this.
        String settingString;

        if (checkFileExists(settingsPath)) {
            System.out.println("Using custom JFR settings:");
            settingString = settingsPath.toString();

            settingArg = settingArg.replace("#PROFILESETTINGSLOCATION#", settingString);
        }
        else {
            settingArg = settingArg.replace("#PROFILESETTINGSLOCATION#", "profile");
        }
        // check whether jfr is to be enabled.
        // default strings to be added, then conditionally add based on the context
        // transform list into array
        List<String> argsList = new ArrayList<>();

        Path powerResultsOutputDirectory = Paths.get(powerMonitorOutputDir);

        if (!usingWindows) {
            argsList.addAll(List.of(new String[] {
                    "-javaagent:" + newJoularJXLocation,
                    "-Djoularjx.config=" + joularJXConfigLocation,
                    "-Djoularjx.csv.results.directory=" + powerResultsOutputDirectory
            }));
        }
        else {
            argsList.addAll(List.of(new String[] {
                    "-javaagent:" + newPowerMonitorLocation,
                    "-Djpowermonitor.csv.results.directory=" + powerResultsOutputDirectory
            }));
        }

        if (profileJFR) {
            // append jfr args
            String flightRecorderArgs =
                    "-XX:StartFlightRecording=filename="
                            // "<timestamp>-output.jfr"
                            + flightRecorderOutputDir + File.separator
                            + timestamp +"-%p-output.jfr" + ","
                            + settingArg + ","
                            + "maxsize=500MB";
            argsList.add(flightRecorderArgs);
        }

        if (disableJit) {
            String disableJIT = "-Xint";
            argsList.add(disableJIT);
            System.out.println("BENCHMARK-CORE: JIT disabled.");
        }

        if (jitOptions) {
            //String printCompilation = "-XX:+PrintCompilation";
            String unlockDiagnosticVMOptions = "-XX:+UnlockDiagnosticVMOptions";
            //String printInlining = "-XX:+PrintInlining";
            argsList.add(unlockDiagnosticVMOptions);
            //argsList.add(printCompilation);
            //argsList.add(printInlining);

/*            argsList.add("-XX:+LogCompilation");
            argsList.add("-XX:LogFile=jitLogs/%p-compilation.log");
            argsList.add("-XX:+PrintAssembly");*/

            argsList.add("-XX:+UnlockExperimentalVMOptions");
            argsList.add("-XX:ReservedCodeCacheSize=100M");
            argsList.add("-XX:MaxInlineSize=10000");
            argsList.add("-XX:FreqInlineSize=10000");
            argsList.add("-XX:-TieredCompilation");
            argsList.add("-XX:MaxInlineLevel=30");
            argsList.add("-XX:InlineSmallCode=10000");




            System.out.println("BENCHMARK-CORE: JIT options enabled.");
        }

        return argsList.toArray(String[]::new);
    }


}
