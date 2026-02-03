package S3112824.model.joularJX;

import S3112824.model.joularJX.measurement.*;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.MappingIterator;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.*;

public class JoularCSVParser {

    /**
     * This method returns a list of PowerMonitorDataPoint objects from a single CSV file.
     * @param csvLocation
     * @return
     */
    private List<JoularJXDatapoint> parseSingleDirectory(Path csvLocation) {

        CsvMapper csvMapper = CsvMapper.builder().enable(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES).build();
        csvMapper.registerModule(new JavaTimeModule());

        CsvSchema schema = CsvSchema.emptySchema().withHeader();

        return List.of();
    }

    public JoularCSVParser() {}

    /**
     * This method returns a list of PowerMonitorDataPoint objects from a single CSV file.
     * @param fileToRead
     * @return
     */
    public List<JoularJXDatapoint> parseCSV(File fileToRead) {
        List<JoularJXDatapoint> datapoints = new ArrayList<>();

        File parentDirectory = fileToRead.getParentFile();

        while (parentDirectory != null && !parentDirectory.getName().matches("\\d+-\\d+")) {
            parentDirectory = parentDirectory.getParentFile();
        }

        if (parentDirectory == null) {
            throw new RuntimeException("Could not find parent directory of CSV file.");
        }


        String parentDirectoryName = parentDirectory.getName();
        String[] parentDirectoryNameParts = parentDirectoryName.split("-");

        String parentProcessID = parentDirectoryNameParts[0];
        String parentTimestampMillis = parentDirectoryNameParts[1];

        String fileName = fileToRead.getName();

        if (fileName.contains("evolution")) {
            datapoints.addAll(parseEvolutionCSV(fileToRead, parentProcessID, parentTimestampMillis));
        }
        else if (fileName.contains("call-tree")) {
            datapoints.addAll(parseCallTreeCSV(fileToRead, parentProcessID, parentTimestampMillis));
        }
        else if (fileName.contains("methods")) {
            datapoints.addAll(parseMethodCSV(fileToRead, parentProcessID, parentTimestampMillis));
        }
        return datapoints;
    }

    private List<RuntimeDatapoint> parseMethodCSV(File fileToRead, String parentProcessID, String parentTimestampMillis) {
        List<RuntimeDatapoint> datapoints = new ArrayList<>();

        try (BufferedReader bufferedReader = new BufferedReader(new FileReader(fileToRead))) {
            String line;
            Queue<String> rowData = new LinkedList<>();

            while ((line = bufferedReader.readLine()) != null) {
                rowData.addAll(List.of(line.split(",")));
                RuntimeDatapoint runtimeDatapoint;
                try {
                    runtimeDatapoint = new RuntimeDatapoint(Long.parseLong(parentProcessID), Long.parseLong(parentTimestampMillis), fileToRead.toPath());
                }
                catch (Exception e) {
                    throw new RuntimeException("Could not parse CSV file: " + fileToRead.getName(), e);
                }

                String fileName = fileToRead.getName();
                String[] fileNameParts = fileName.split("-");

                runtimeDatapoint.setProcessID(Long.parseLong(fileNameParts[1]));

                if (fileNameParts.length == 6) {
                    runtimeDatapoint.setTimestampMillis(Long.parseLong(fileNameParts[2])); // bug present on this line, parsing the file input wrongly as a number, for input string "all".
                }


                runtimeDatapoint.setMethodName(rowData.poll());

                runtimeDatapoint.setPowerValue(
                        BigDecimal.valueOf(
                                Double.parseDouble(Objects.requireNonNull(rowData.poll()))
                        )
                );

                if (fileName.contains("filtered")) {
                    runtimeDatapoint.setFiltered(true);
                }

                datapoints.add(runtimeDatapoint);
            }
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }

        return datapoints;
    }

    private List<CallTreeDatapoint> parseCallTreeCSV(File fileToRead, String parentProcessID, String parentTimestampMillis) {
        List<CallTreeDatapoint> datapoints = new ArrayList<>();

        try (BufferedReader bufferedReader = new BufferedReader(new FileReader(fileToRead))) {

            String line;
            Deque<String> rowData = new LinkedList<>();

            while ((line = bufferedReader.readLine()) != null) {
                rowData.addAll(List.of(line.split(",")));
                CallTreeDatapoint callTreeDatapoint;

                try {
                    callTreeDatapoint = new CallTreeDatapoint(Long.parseLong(parentProcessID), Long.parseLong(parentTimestampMillis),fileToRead.toPath());
                }
                catch (Exception e) {
                    throw new RuntimeException("Could not parse CSV file: " + fileToRead.getName(), e);
                }


                String fileName = fileToRead.getName();
                String[] fileNameParts = fileName.split("-");

                try {
                    // process id stored in the file name at pos 2
                    callTreeDatapoint.setProcessID(Long.parseLong(fileNameParts[1]));

                    callTreeDatapoint.setPowerValue(
                            BigDecimal.valueOf(
                                    Double.parseDouble(rowData.pollLast())
                            )
                    );

                    for (int i = 0; i < rowData.size(); i++) {
                        callTreeDatapoint.addToCallTree(rowData.poll());
                    }
                }
                catch (Exception e) {
                    throw new RuntimeException("Could not parse CSV file: " + fileToRead.getName(), e);
                }


                if (fileName.contains("filtered")) {
                    callTreeDatapoint.setFiltered(true);
                }

                datapoints.add(callTreeDatapoint);
            }
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
        return datapoints;
    }


    private List<EvolutionDatapoint> parseEvolutionCSV(File fileToRead, String parentProcessID, String parentTimestampMillis) {
        List<EvolutionDatapoint> datapoint = new ArrayList<>();

        try (BufferedReader bufferedReader = new BufferedReader(new FileReader(fileToRead))) {

            String line;
            Queue<String> rowData = new LinkedList<>();

            while ((line = bufferedReader.readLine()) != null) {
                rowData.addAll(List.of(line.split(",")));
                EvolutionDatapoint evolutionDatapoint;
                try {
                    evolutionDatapoint = new EvolutionDatapoint(Long.parseLong(parentProcessID), Long.parseLong(parentTimestampMillis), fileToRead.toPath());

                }
                catch (Exception e) {
                    throw new RuntimeException("Could not parse CSV file: " + fileToRead.getName(), e);
                }


                String fileName = fileToRead.getName();
                String[] fileNameParts = fileName.split("-");

                try {
                    // process ID stored in the file name at pos 2
                    evolutionDatapoint.setProcessID(Long.parseLong(fileNameParts[1]));

                    // method name stored in the file name at pos 3
                    evolutionDatapoint.setMethodName(fileNameParts[2]);

                    // timestamp stored in column 1
                    evolutionDatapoint.setTimestampMillis(
                            Long.parseLong(Objects.requireNonNull(rowData.poll()))
                    );

                    // power value stored in column 2
                    evolutionDatapoint.setPowerValue(Objects.requireNonNull(
                            BigDecimal.valueOf(
                                    Double.parseDouble(Objects.requireNonNull(rowData.poll())))
                    ));
                }
                catch (Exception e) {
                    throw new RuntimeException("Could not parse CSV file: " + fileToRead.getName(), e);
                }

                if (fileName.contains("filtered")) {
                    evolutionDatapoint.setFiltered(true);
                }

                datapoint.add(evolutionDatapoint);
            }
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }


        //datapoint = new EvolutionDatapoint(parentProcessID, Long.parseLong(parentTimestampMillis), );
        return datapoint;
    }
}
