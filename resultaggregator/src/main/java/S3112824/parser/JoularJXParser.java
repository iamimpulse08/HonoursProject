package S3112824.parser;

import S3112824.model.joularJX.JoularJXList;
import S3112824.model.joularJX.models.BenchmarkIteration;
import S3112824.model.joularJX.models.JoularJXDatapoint;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static S3112824.parser.JoularJXParser.DatapointType.*;

public class JoularJXParser {

    Path outputDir;
    String timestamp;

    public JoularJXParser(String outputDir, String timestamp) {
        this.outputDir = Path.of(outputDir);
        this.timestamp = timestamp;
    }

    public enum DatapointType {
        ALL_RUNTIME_METHODS("all-runtime-methods"),
        FILTERED_RUNTIME_METHODS("filtered-runtime-methods"),
        ALL_TOTAL_METHODS("all-total-methods"),
        FILTERED_TOTAL_METHODS("filtered-total-methods")
        ;

        final String spelling;

        DatapointType(String spelling) {
            this.spelling = spelling;
        }

        public String getSpelling() {
            return spelling;
        }
    }

    /**
     * The entry method to begin parsing the results of a specific timestamp.
     */
    public void parseJoularJXResults() {
        Path directoryPath = Paths.get("./results/joularJX/", timestamp);

        File[] collectionTypes = directoryPath.toFile().listFiles();
        if (collectionTypes == null) {return;}

        for (File collectionTypeDirectory : collectionTypes) {
            directoryPath = Paths.get(collectionTypeDirectory.getPath(), "subtype");
            File[] subTypes = directoryPath.toFile().listFiles();

            if (subTypes == null) {continue;}

            for (File subtypeDirectory : subTypes) {

                File[] softwareLibraries = subtypeDirectory.listFiles();
                if (softwareLibraries == null) {continue;}


                for (File softwareLibrary : softwareLibraries) { // now within ./commons
                    parseSoftwareLibrary(softwareLibrary, softwareLibrary.toPath());
                }
            }
        }
    }

    /**
     * This method parses a single software library, which is the directory of the software library to parse, e.g. Commons, Guava, Base
     * </p>
     * It parses the results from a Benchmark Iteration into a List for various other methods to use.
     *
     * @param softwareLibrary     The directory of the software library to parse.
     * @param softwareLibraryPath
     */
    private void parseSoftwareLibrary(File softwareLibrary, Path softwareLibraryPath) {


        File[] runDirectories = softwareLibrary.listFiles();

        if (runDirectories == null) {return;}

        List<BenchmarkIteration> benchmarkIterations = new ArrayList<>();

        for (File runDirectory : runDirectories) {
            benchmarkIterations.addAll(parseRunDirectory(runDirectory));
        }

        try {
            writeResultsToFile(benchmarkIterations, softwareLibraryPath);
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * This method writes the results of a single Benchmark Iteration into their respective CSV files.
     * <p>
     * </p>
     * It takes a list of benchmark iterations performed using FORKs spun off in the JVM by the parent process.
     *
     * @param benchmarkIterations
     * @param softwareLibraryPath
     * @throws IOException
     */
    public void writeResultsToFile(List<BenchmarkIteration> benchmarkIterations, Path softwareLibraryPath) throws IOException {


        List<JoularJXList> joularJXDatapoints = new ArrayList<>();


        for (BenchmarkIteration benchmarkIteration : benchmarkIterations) {

            String aggregatorDir = "results/aggregator";
            String[] parentDirParts = benchmarkIteration.getWorkingDirectory().getParentFile().getPath().split("joularJX/");

            // "results/aggregator/2026-02-05-16-43-16"
            Path outputDir = Path.of(aggregatorDir, parentDirParts[1]);

            List<JoularJXList> datapointsRelevantToIteration = new ArrayList<>(getJoularJXLists(benchmarkIteration));
            joularJXDatapoints.addAll(datapointsRelevantToIteration);

            String baseFileName = benchmarkIteration.getProcessID() + "-" + benchmarkIteration.getParentProcessTimestampMillis() + "-";

            for (JoularJXList joularJXDatapoint : datapointsRelevantToIteration) {
                String outputFileName = baseFileName + joularJXDatapoint.getDatapointType().getSpelling() + ".csv";

                Path filePath = outputDir.resolve(outputFileName);
                File outputFile = filePath.toFile();


                // Create the output directory if it doesn't exist and write to the file pre-emptively.
                Files.createDirectories(outputDir);
                writeDatapointsToSingleFile(joularJXDatapoint.getJoularJXDatapoints(), outputFile);
            }
        }

        // this contains a list of datapoints from all iterations, which can be filtered by Type.
        List<JoularJXList> collapsedDatapoints = getCollapsedJoularJXDatapoints(joularJXDatapoints);

        for (JoularJXList collapsedDatapoint : collapsedDatapoints) {


            Path filePath = Path.of("results/aggregator", timestamp, String.valueOf(buildFileName(softwareLibraryPath, collapsedDatapoint, timestamp)));

            Files.createDirectories(filePath.getParent());

            writeDatapointsToSingleFile(collapsedDatapoint.getJoularJXDatapoints(), filePath.toFile());
        }
    }

    /**
     * This function handles naming the output files by capturing specific tokens within the file path of the software library, as listed in the 1st parameter.
     *
     * <p></p>
     * This function then joins broken parts of the string back together, replacing the naming convention from "_" to "-" within anywhere on the right-hand side of the split file path (index 1)
     *
     * @param softwareLibraryPath
     * @param collapsedDatapoint
     * @param timestamp
     * @return
     */
    private static Path buildFileName(final Path softwareLibraryPath, final JoularJXList collapsedDatapoint, final String timestamp) {

        // captures "subtype/UNMODIFIABLE_ORDERED_MAP_DECORATOR" of input string: "results/aggregator/2026-02-05-16-43-16/MAPS/subtype/UNMODIFIABLE_ORDERED_MAP_DECORATOR/COMMONS/run-0/7739-1770310621272-all-runtime-methods.csv"
        Pattern pattern = Pattern.compile("subtype/.+?(?=/)");
        Matcher matcher = pattern.matcher(softwareLibraryPath.toString());

        if (!matcher.find()) throw new RuntimeException("Could not find subtype directory in path: " + softwareLibraryPath + ". With Input String/Path: " + softwareLibraryPath);


        String[] partsOfString = pattern.split(matcher.group());
        StringBuilder stringBuilder = new StringBuilder();
        for (String part : partsOfString) {
            stringBuilder.append(part);
        }
        String subType = stringBuilder.toString().split("/")[1];
        subType = subType.replaceAll("_", "-");

        return Path.of(timestamp + "_" + subType +"_"+ collapsedDatapoint.getDatapointType().getSpelling()+".csv");
    }

    private List<JoularJXList> getCollapsedJoularJXDatapoints(List<JoularJXList> joularJXDatapointsFromIterations) {

        List<JoularJXList> collapsedDatapoints = new ArrayList<>();

        Map<DatapointType, List<JoularJXDatapoint>> collapsedDatapointsByType = new LinkedHashMap<>();


        for (JoularJXList joularJXDatapoint : joularJXDatapointsFromIterations) {
            collapsedDatapointsByType.putIfAbsent(joularJXDatapoint.getDatapointType(), new ArrayList<>());
            collapsedDatapointsByType.get(joularJXDatapoint.getDatapointType()).addAll(joularJXDatapoint.getJoularJXDatapoints());
        }

        collapsedDatapointsByType.forEach((datapointType, datapoints) -> collapsedDatapoints.add(new JoularJXList(datapoints, datapointType)));

        return collapsedDatapoints;
    }


    private static List<JoularJXList> getJoularJXLists(BenchmarkIteration benchmarkIteration) {
        JoularJXList allRuntimeMethodsDatapoints = new JoularJXList(benchmarkIteration.getAllRuntimeMethodsDatapoints(), ALL_RUNTIME_METHODS);
        JoularJXList filteredRuntimeMethodDatapoints = new JoularJXList(benchmarkIteration.getAppRuntimeMethodsDatapoints(), FILTERED_RUNTIME_METHODS);
        JoularJXList allTotalMethodsDatapoints = new JoularJXList(benchmarkIteration.getAllTotalMethodsDatapoints(), ALL_TOTAL_METHODS);
        JoularJXList filteredTotalMethodDatapoints = new JoularJXList(benchmarkIteration.getAppTotalMethodsDatapoints(), FILTERED_TOTAL_METHODS);

        return new ArrayList<>(List.of(allRuntimeMethodsDatapoints, filteredRuntimeMethodDatapoints, allTotalMethodsDatapoints, filteredTotalMethodDatapoints));
    }

    public void writeDatapointsToSingleFile(List<JoularJXDatapoint> listOfJoularJXDatapoints, File outputFile) {

        if (listOfJoularJXDatapoints.isEmpty()) {
            System.out.println("No data to write to file.");
            return;
        }

        CsvMapper csvMapper = new CsvMapper();
        CsvSchema.Builder builder = CsvSchema.builder();

        // create a JSONNode to get the column names from
        JoularJXDatapoint firstDatapoint = listOfJoularJXDatapoints.getFirst();
        JsonNode joularJXColumNames = csvMapper.valueToTree(firstDatapoint);
        joularJXColumNames.fieldNames().forEachRemaining(builder::addColumn);

        CsvSchema schema = builder.build().withHeader();
        ObjectWriter writer = csvMapper.writer(schema);

        try {
            writer.writeValue(outputFile, listOfJoularJXDatapoints);
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }

        System.out.println(outputFile);
    }

    // TODO : Return a list of JoularJXDatapoints
    private List<BenchmarkIteration> parseRunDirectory(File runDirectory) {

        File[] benchmarkIterations = runDirectory.listFiles();
        if (benchmarkIterations == null) {return List.of();}

        ArrayList<BenchmarkIteration> benchmarkIterationList = new ArrayList<>();

        for (File benchmarkIterationDirectory : benchmarkIterations) {

            // benchmark iteration directory is "commons/run-0/<benchmarkIterationName>"
            String benchmarkIterationName = benchmarkIterationDirectory.getName();
            String[] benchmarkIterationNameParts = benchmarkIterationName.split("-");

            BenchmarkIteration benchmarkIteration = new BenchmarkIteration(Long.parseLong(benchmarkIterationNameParts[0]), Long.parseLong(benchmarkIterationNameParts[1]), benchmarkIterationDirectory);
            benchmarkIteration.parseDirectory();
            benchmarkIterationList.add(benchmarkIteration);
        }
        return benchmarkIterationList;
    }
}