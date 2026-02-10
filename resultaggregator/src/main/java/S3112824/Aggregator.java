package S3112824;

import S3112824.model.AggregatedDatapoint;
import S3112824.model.FlightRecorderDataPoint;
import S3112824.model.MeasurementResultDatapoint;
import S3112824.parser.JFRResultParser;
import S3112824.parser.JoularJXParser;
import S3112824.parser.PowerMonitorResultParser;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.sampullara.cli.Args;
import com.sampullara.cli.Argument;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Aggregator {

    @Argument(alias = "o", description = "The output directory to write the aggregated results to.")
    private static String outputDirectory = new File("results/aggregator").getAbsolutePath();// eccentric windows bug with Java, where "/" must be included at the start of the directory name....

    @Argument(alias = "rd", description = "The timestamp of the results directory to aggregate.")
    private static String resultDirectoryTimestamp = "2026-01-17-03-05-10";

    @Argument(alias = "f", description = "The filter to apply to the JFR results.")
    private static boolean filterByOnlyEnergy = true;

    /**
     * This variable is false due to the time investment this would end up requiring, and I need to move onto something else.
     */
    @Argument(alias = "jfrParse", description = "Parse JFR datapoints, and attempt to map them to JPM datapoints")
    private static boolean parseAndAggregateJFR = false;




    public String getOutputDirectory() {
        return outputDirectory;
    }

    public void setOutputDirectory(String outputDirectory) {
        Aggregator.outputDirectory = outputDirectory;
    }

    public String getResultDirectoryTimestamp() {
        return resultDirectoryTimestamp;
    }

    public void setResultDirectoryTimestamp(String resultDirectoryTimestamp) {
        Aggregator.resultDirectoryTimestamp = resultDirectoryTimestamp;
    }

    public static void main(String[] args) throws IOException {
        List<String> unparsedArgs = Args.parseOrExit(Aggregator.class, args);

        Aggregator aggregator = new Aggregator();
        aggregator.setAndWriteDatapointsForEachRun(outputDirectory, resultDirectoryTimestamp);

    }

    private final JFRResultParser jfrResultParser = new JFRResultParser();
    private final PowerMonitorResultParser powerMonitorResultParser = new PowerMonitorResultParser();

    private Map<String, Object> flattenJsonNode(JsonNode jsonNode, String prefix) {

        Iterator<String> fieldNames = jsonNode.fieldNames();
        LinkedHashMap<String, Object> flattenedNode = new LinkedHashMap<>();

        List<String> fieldNamesList = new ArrayList<>();
        while (fieldNames.hasNext()) {
            fieldNamesList.add(fieldNames.next());
        }

        for (String fieldName : fieldNamesList) {
            if (fieldName.equals("timestampMillis")) {
                continue;
            }
            flattenedNode.put(prefix + "_" + fieldName, jsonNode.get(fieldName));
        }
        return flattenedNode;
    }

    private void writeAggregatesToFile(File file, List<AggregatedDatapoint> datapoints) throws IOException {
        if (datapoints.isEmpty()) {
            System.out.println("No data to write to file.");
            return;
        }

        // add a custom formatter for time fields within
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd'T'HH:mm:ss-SSS");
        JavaTimeModule timeModule = new JavaTimeModule();
        timeModule.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(formatter));
        timeModule.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(formatter));

        ObjectMapper mapper = new ObjectMapper().registerModule(timeModule);

        List<Map<String, Object>> flattenedNodes = new ArrayList<>();
        Set<String> allColumnNames = new LinkedHashSet<>();


        for (AggregatedDatapoint aggregatedDatapoint : datapoints) {
            Map<String, Object> flattenedNode = new LinkedHashMap<>();

            if (aggregatedDatapoint.getFlightRecorderDataPoint() != null) {
                JsonNode powerMonitorNode = mapper.valueToTree(aggregatedDatapoint.getFlightRecorderDataPoint());
                flattenedNode.putAll(flattenJsonNode(powerMonitorNode, "jfr"));
            }

            if (aggregatedDatapoint.getPowerMonitorDataPoint() != null) {
                JsonNode powerMonitorNode = mapper.valueToTree(aggregatedDatapoint.getPowerMonitorDataPoint());
                flattenedNode.putAll(flattenJsonNode(powerMonitorNode, "jpm"));
            }

            flattenedNode.put("timestampMillis", aggregatedDatapoint.getTimestampMillis());
            flattenedNodes.add(flattenedNode);
            allColumnNames.addAll(flattenedNode.keySet());
        }

        // finally add the timestamp column, because both objects share it as a duplicate.
        allColumnNames.add("timestampMillis");

        CsvSchema.Builder builder = CsvSchema.builder();
        for (String columnName : allColumnNames) {
            builder.addColumn(columnName);
        }

        CsvSchema csvSchema = builder.build().withHeader();
        CsvMapper csvMapper = (CsvMapper) new CsvMapper().registerModule(timeModule);
        ObjectWriter writer = csvMapper.writer(csvSchema);

        writer.writeValue(file, flattenedNodes);

    }

    private void writeResultsToFile(File file, List<MeasurementResultDatapoint> data) throws IOException {
        if (data.isEmpty()) {
            System.out.println("No data to write to file.");
            return;
        }

        // add a custom formatter for time fields within
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd'T'HH:mm:ss-SSS");
        JavaTimeModule timeModule = new JavaTimeModule();
        timeModule.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(formatter));
        timeModule.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(formatter));


        Set<String> allColumnNames = new LinkedHashSet<>(); // Column Names used by every node
        // For every datapoint, convert to node and extract the columns.
        ObjectMapper mapper = new ObjectMapper().registerModule(timeModule);
        List<JsonNode> nodes = new ArrayList<>();
        for (MeasurementResultDatapoint datapoint : data) {
            JsonNode node = mapper.valueToTree(datapoint);
            nodes.add(node);
            node.fieldNames().forEachRemaining(allColumnNames::add); // All columns from the order of declaration within the method. (?)
        }

        // Add every column that is possible per object possible to the CSV schema.
        CsvSchema.Builder builder = CsvSchema.builder();
        for (String columnName : allColumnNames) {
            builder.addColumn(columnName);
        }
        CsvSchema csvSchema = builder.build().withHeader();

        // create csvMapper with time module already applied to the object to extend its functionality.
        CsvMapper csvMapper = (CsvMapper) new CsvMapper().registerModule(timeModule);
        ObjectWriter writer = csvMapper.writer(csvSchema); // additionally pull out the writer to its own thing, for use later (?).

        // creates the file with the directory already created previously.
        Path absolutePath = file.toPath().toAbsolutePath();
        Path parentDirectory = absolutePath.getParent();

        if (parentDirectory != null) {
            Files.createDirectories(parentDirectory);
        }

        writer.writeValue(file, nodes);

        System.out.println("Results written to " + file.getAbsolutePath());
    }

    /**
     * This variable holds a list of datapoints which is sized to the number of runs, e.g. 5 runs -> 5 lists.
     * <p>
     * Each list within this data structure contains a list of datapoints for jPowerMonitor.
     */
    List<List<MeasurementResultDatapoint>> jpmDatapoints = new ArrayList<>();

    /**
     * This variable holds a list of datapoints which is sized to the number of runs, e.g. 5 runs -> 5 lists.
     * <p>
     * Each list within this data structure contains a list of datapoints for java flight recorder.
     */
    List<List<MeasurementResultDatapoint>> jfrDatapoints = new ArrayList<>();

    /**
     * This variable holds a mapping of aggregated datapoints (a wrapper class for FlightRecorderDataPoint and PowerMonitorDataPoint) to their respective timestamps.
     * <p>
     * Flight Recorder Datapoints can be null.
     */
    Map<Long, AggregatedDatapoint> aggregatedDataMappedToTimestamps = new HashMap<>();

    public static boolean isFilterByOnlyEnergy() {
        return filterByOnlyEnergy;
    }

    public JFRResultParser getJfrResultParser() {
        return jfrResultParser;
    }

    public PowerMonitorResultParser getPowerMonitorResultParser() {
        return powerMonitorResultParser;
    }

    public List<List<MeasurementResultDatapoint>> getJpmDatapoints() {
        return jpmDatapoints;
    }

    public List<List<MeasurementResultDatapoint>> getJfrDatapoints() {
        return jfrDatapoints;
    }

    /**
     * Use this function to write the results of all collection methods to a CSV file.
     * This method appends the timestamp to the output directory through its execution.
     *
     * @param outputDirectory          The directory to output the results to, typically "../results/aggregator"; Do not add File.separator to the end of this string.
     * @param resultDirectoryTimestamp The timestamp of the results directory to aggregate.
     */
    public void setAndWriteDatapointsForEachRun(String outputDirectory, String resultDirectoryTimestamp) throws IOException {
        Aggregator.outputDirectory = outputDirectory;
        Aggregator.resultDirectoryTimestamp = resultDirectoryTimestamp;
        // updating the static fields of this object to match that of the caller

        // TODO Refactor this to account for multiple runs: both input and output directories..
        // TODO : Make this method grab one OR multiple instances of Datapoints (of each type)
        Path baseOutputDirectory = Paths.get(outputDirectory, resultDirectoryTimestamp);
        Files.createDirectories(baseOutputDirectory);

        // TODO : re-implement writing to file using collected datapoints.
        // TODO implement the power monitor DTO logic, and aggregating based on timestamps.
        // TODO : This method could do with a refactor, to extract the logic of gathering all datapoints, setting datapoints, etc.
        List<MeasurementResultDatapoint> jfrDatapointsLIST = fetchListOfDatapointForSoftwareName(baseOutputDirectory, outputDirectory, "jfr");
        List<MeasurementResultDatapoint> jpmDatapointsLIST = fetchListOfDatapointForSoftwareName(baseOutputDirectory, outputDirectory, "jPowerMonitor");

        JoularJXParser joularJXParser = new JoularJXParser(outputDirectory, resultDirectoryTimestamp);
        joularJXParser.parseJoularJXResults();

    }

    private void writeAggregatedDatapoints(String outputDirectory, String resultDirectoryTimestamp, Map<Long, AggregatedDatapoint> aggregatedDatapoints) {
        Path filePath = Paths.get(outputDirectory, resultDirectoryTimestamp, "aggregatedDatapoints.csv");
        File file = new File(filePath.toUri());

        List<AggregatedDatapoint> aggregatedDatapointsList = new ArrayList<>(aggregatedDatapoints.values());

        aggregatedDatapointsList.sort(Comparator.comparing(AggregatedDatapoint::getTimestampMillis));

        try {
            writeAggregatesToFile(file, new ArrayList<>(aggregatedDatapoints.values()));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private List<MeasurementResultDatapoint> fetchListOfDatapointForSoftwareName(Path baseOutputDirectory, String outputDirectory, String softwareName) throws IOException {

        List<MeasurementResultDatapoint> datapoints = new ArrayList<>();
        Path toolDirectory = Paths.get("results", softwareName, resultDirectoryTimestamp);
        File[] collectionTypes = toolDirectory.toFile().listFiles();

        if (collectionTypes == null) {
            return datapoints; // empty list, return early.
        }

        /*
        The following code is jank bruteforce and could probably be optimised, however, I want all of my collections to be aggregated at once.
         */
        for (File collectionTypeDirectory : collectionTypes) {
            if (collectionTypeDirectory.isDirectory()) {
                File[] subtypeDir = collectionTypeDirectory.listFiles();
                String collectionTypeName = collectionTypeDirectory.getName();
                if (subtypeDir == null) {
                    continue;
                }

                for (File subtypeName : subtypeDir) {
                    if (subtypeName == null) {
                        continue;
                    }

                    if (subtypeName.isDirectory()) {
                        File[] softwareNames = subtypeName.listFiles();

                        if (softwareNames == null) {
                            continue;
                        }

                        for (File openSourceSoftware : softwareNames) {
                            File[] library = openSourceSoftware.listFiles();
                            String collectionSubTypeName = openSourceSoftware.getName();
                            if (library == null) {
                                continue;
                            }
                            for (File runDirectories : library) {
                                // now inside "Guava/COMMONS/*".
                                String libraryName = runDirectories.getName();
                                datapoints.addAll(retrieveMeasurementsFromFiles(baseOutputDirectory, resultDirectoryTimestamp, outputDirectory, softwareName, collectionTypeName, collectionSubTypeName, libraryName, runDirectories));
                            }
                        }
                    }
                }
            }
        }


        // as datapoints is empty by default, return this if nothing exists.
        datapoints.sort(Comparator.comparing(MeasurementResultDatapoint::getTimestampMillis));
        return datapoints;
    }

    public static void writeJSONToFile(String json, Path filePath) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            Files.writeString(filePath, json);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // TODO : potentially reform the URI from using "subtype" hard coded.
    /**
     * This method retrieves all measurements from "results/{softwareName}/{timestamp}/"{collectionType}/subtype/{collectionSubType}/{libraryName}/"
     * @param baseOutputDirectory The path to "results/aggregator/timestamp"
     * @param resultDirectoryTimestamp The timestamp of the results directory to aggregate, keeps files sorted by date, so that when we're doing statistics we can see change / time (?)
     * @param outputDirectory The path to "results/aggregator"
     * @param softwareName The software which took the measurement e.g. "jPowerMonitor" or "JFR".
     * @param collectionType The type of collection e.g. "MAPS" or "SETS"
     * @param collectionSubType The subtype of a collection, e.g. "ImmutableMap", "ImmutableMap_Copy_Of", "ImmutableMap_Builder_Build", "ImmutableMap_get", "ImmutableMap_Builder_put"
     * @param libraryName The name of the library which took the measurement e.g. "Guava" or "COMMONS"
     * @param runDirectories The directories where "run-0", "run-1", etc. exist.
    **/
    List<MeasurementResultDatapoint> retrieveMeasurementsFromFiles(Path baseOutputDirectory, String resultDirectoryTimestamp, String outputDirectory, String softwareName, String collectionType, String collectionSubType, String libraryName, File runDirectories) throws IOException {

        List<MeasurementResultDatapoint> measurements = new ArrayList<>();

        for (File runDirectory : Objects.requireNonNull(runDirectories.listFiles())) {

            if (runDirectory.isDirectory()) { // checking to ensure the current file matches the directory "run".
                File[] softwareOutputFiles = runDirectory.listFiles();

                if (softwareOutputFiles == null) {
                    continue; // no files, just return early.
                }

                // get the name of the current directory, e.g. run-0, run-1, etc.
                String runIteration = runDirectory.getName();
                List<MeasurementResultDatapoint> measurementResults = new ArrayList<>();

                for (File jpmOrJfrFile : softwareOutputFiles) {
                    Path softwareResult = Paths.get(jpmOrJfrFile.toURI());

                    measurementResults.addAll(fetchDatapointListFromFile(outputDirectory, softwareResult));
                }

                // why am I adding all files to this list?.
                measurements.addAll(measurementResults);

                // append "run-0", or "run-1" to the file path as a directory.
                Path timestampedDirectory = baseOutputDirectory.resolve(Paths.get(collectionSubType));

                // create all parent directories as they may not exist.
                Files.createDirectories(timestampedDirectory);

                File fileToWrite = timestampedDirectory.resolve(runIteration + "-"
                        +  softwareName + "-"
                        + collectionType + "-"
                        + collectionSubType + "-"
                        + libraryName + "-"
                        + resultDirectoryTimestamp
                        + ".csv").toFile();

                // sort file before writing.
                measurementResults.sort(Comparator.comparing(MeasurementResultDatapoint::getTimestampMillis));
                writeResultsToFile(fileToWrite, measurementResults);
            }
        }
        return measurements;
    }

    /**
     * Retrieves all datapoints for a specified file.
     *
     * @param resultDirectoryTimestamp
     * @param filePath
     * @return
     */
    private List<MeasurementResultDatapoint> retrieveDataPointsForSingleFile(String resultDirectoryTimestamp, Path filePath, String fileName) {
        List<MeasurementResultDatapoint> datapoints = List.of();

        if (!parseAndAggregateJFR && fileName.contains("output.jfr")) {
            System.out.println("Skipping JFR data points as they are not being aggregated (check args if this was not intentional).");
            return datapoints;
        }

        if (parseAndAggregateJFR && fileName.contains("output.jfr")) {
            // TODO : Flatten JFR datapoints.
            datapoints = jfrResultParser.parseOutputFileToListOfRespectiveObjects(resultDirectoryTimestamp, filePath, filterByOnlyEnergy);
        }
        else if (fileName.contains("jPowerMonitor")) {
            datapoints = powerMonitorResultParser.parseOutputFileToListOfRespectiveObjects(resultDirectoryTimestamp, filePath, filterByOnlyEnergy);
        }
        return datapoints;
    }

    /**
     * Use this method to retrieve a list of datapoints from a given filepath and timestamp.
     *
     * @param resultDirectoryTimestamp The timestamp of the results directory to aggregate.
     * @param filePath                 The path of the file to draw data from.
     * @return Returns the datapoints that were written to the file.
     */
    private List<MeasurementResultDatapoint> fetchDatapointListFromFile(String resultDirectoryTimestamp, Path filePath) {

        // creates a string of, "../results/aggregator/<timestamp>/<outputFileName>.csv"
        String fileName = filePath.getFileName().toString();

        // Generate Data to Map to JSON format, this de-duplicates all jpmDataPoints due to it being a Set as the underlying structure for elements being inserted..
        return retrieveDataPointsForSingleFile(resultDirectoryTimestamp, filePath, fileName);
    }



    private Map<Long, MeasurementResultDatapoint> getMappedVersionOfDatapoints(List<List<MeasurementResultDatapoint>> datapoints) {
        Map<Long, MeasurementResultDatapoint> jpmMap = new HashMap<>();

        for (List<MeasurementResultDatapoint> list : datapoints) {
            for (MeasurementResultDatapoint datapoint : list) {
                jpmMap.put(datapoint.getTimestampMillis(), datapoint);
            }
        }
        return jpmMap;
    }

    /**
     * Provide a sorted list of Java Flight Recorder datapoints, and jPowerMonitor datapoints,
     * and receive a list of JPM datapoints mapped to a list of JFR datapoints which lies between the current timestamp
     * and the next timestamp.
     *
     * @param jfr
     * @param jpm
     */
    private Map<MeasurementResultDatapoint, List<MeasurementResultDatapoint>> aggregateGroupedJFRtoJPM(List<MeasurementResultDatapoint> jfr, List<MeasurementResultDatapoint> jpm) {

        Instant currentTime;
        Instant nextTime;
        FlightRecorderDataPoint tempJfrToAppend;
        List<MeasurementResultDatapoint> jfrDataToGroup = new ArrayList<>();
        Map<MeasurementResultDatapoint, List<MeasurementResultDatapoint>> mappedDatapoints = new HashMap<>();

        // for every jpowermonitor datapoint, check every datapoint between
        for (int i = 0; i < jpm.size() - 1; i++) {
            MeasurementResultDatapoint datapoint = jpm.get(i);
            currentTime = Instant.ofEpochMilli(jpm.get(i).getTimestampMillis());
            nextTime = Instant.ofEpochMilli(jpm.get(i + 1).getTimestampMillis());

            for (MeasurementResultDatapoint nonCastDatapoint : jfr) {
                tempJfrToAppend = (FlightRecorderDataPoint) nonCastDatapoint;

                // equivalent to timestamp ms.
                Instant jfrEndTime = tempJfrToAppend.getEndTime();


                // if jfrEndTime >= currentTime && nextTime > endTime (between the ranges).
                if ((currentTime.isBefore(jfrEndTime) || currentTime.equals(jfrEndTime)) && (nextTime.isAfter(jfrEndTime))) {
                    // group results
                    jfrDataToGroup.add(tempJfrToAppend);
                } else if (nextTime.isBefore(jfrEndTime)) {
                    break;
                }
            }
            // clone the array of it gets cleared due to Javas pass by object reference semantics.
            mappedDatapoints.put(datapoint, new ArrayList<>(jfrDataToGroup));
            jfrDataToGroup.clear();
        }

        int sum = 0;
        for (List<MeasurementResultDatapoint> list : mappedDatapoints.values()) {
            sum += list.size();
        }

        System.out.println("Total number of JFR datapoints after aggregation: " + sum);

        return mappedDatapoints;
    }

    /**
     * This method summarises USEFUL information such as
     * - memory allocation statistics
     * - heap summary
     * - CPU load: jvmUser, jvmSystem, machineTotal
     * @param jpmMappedToJFREvents A mapping of a JPM datapoint to a list of JFR data points which lie between the current timestamp and the next timestamp.
     */
    private void summariseJFREvents(Map<MeasurementResultDatapoint, List<MeasurementResultDatapoint>> jpmMappedToJFREvents) {

        // for every entry in the map.
        for (Map.Entry<MeasurementResultDatapoint, List<MeasurementResultDatapoint>> entry : jpmMappedToJFREvents.entrySet()) {
            MeasurementResultDatapoint entryKey = entry.getKey();
            List<MeasurementResultDatapoint> entryValue = entry.getValue();

            // memory allocation statistics
            ArrayList<Long> allocatedMemory = new ArrayList<>(); // the allocations made during "ObjectAllocationInNewTLAB"
            ArrayList<Long> heapSummary = new ArrayList<>(); // the Bytes allocated by objects in the heap.
            ArrayList<String> jvmUser = new ArrayList<>(); // the CPU used by jvmUser
            ArrayList<String> jvmSystem = new ArrayList<>(); // the CPU used by system
            ArrayList<String> machineTotal = new ArrayList<>(); // the CPU used (sum of jvmUser+system (?))


            // for every jfr datapoint associated with this point.
            for (MeasurementResultDatapoint flightRecorderDataPoint : entryValue) {
                FlightRecorderDataPoint cast = (FlightRecorderDataPoint) flightRecorderDataPoint;
                Map<String, Object> jfrDatapointFields;
                String eventName = cast.getEventName();


                jfrDatapointFields = cast.getFieldsMappingFieldToValue();

                if (jfrDatapointFields.isEmpty()) {
                    continue;
                }

                if (eventName.equals("jdk.ObjectAllocationInNewTLAB")) {

                    String size = (String) jfrDatapointFields.get("allocationSize");
                    long longSize = Long.parseLong(size);
                    allocatedMemory.add(longSize);

                }
                else if (eventName.equals("jdk.CPULoad")) {
                    String systemCPU = (String) jfrDatapointFields.get("jvmSystem");
                    float cpuLoadFloat = Float.parseFloat(systemCPU);
                    jvmSystem.add(String.valueOf(cpuLoadFloat*100F));


                    systemCPU = (String) jfrDatapointFields.get("jvmUser");
                    cpuLoadFloat = Float.parseFloat(systemCPU);
                    jvmUser.add(String.valueOf(cpuLoadFloat*100F));

                    systemCPU = (String) jfrDatapointFields.get("machineTotal");
                    cpuLoadFloat = Float.parseFloat(systemCPU);
                    machineTotal.add(String.valueOf(cpuLoadFloat*100F));
                }
            }


            // get average, mean, median, mode.
        }
    }
}
