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
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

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
        List<JoularJXDatapoint> datapoints = List.of();

        // Schema Logic
        CsvMapper csvMapper = CsvMapper.builder().enable(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES).build();
        csvMapper.registerModule(new JavaTimeModule());
        CsvSchema.Builder schema = CsvSchema.builder(); // TODO : Build the schema logic



        File parentDirectory = fileToRead.getParentFile().getParentFile();
        String parentDirectoryName = parentDirectory.getName();
        String[] parentDirectoryNameParts = parentDirectoryName.split("-");

        String parentProcessID = parentDirectoryNameParts[0];
        String parentTimestampMillis = parentDirectoryNameParts[1];

        String fileName = fileToRead.getName();
        String[] fileNameParts = fileName.split("-");
        JoularJXDatapoint datapoint;

        if (fileName.contains("evolution")) {
            datapoint = parseEvolutionCSV(fileToRead, parentProcessID, parentTimestampMillis);
        }
        else if (fileName.contains("calltree")) {
            //datapoint = parseCallTreeCSV(fileToRead, parentProcessID, parentTimestampMillis);
        }
        else if (fileName.contains("methods")) {
            //datapoint = parseMethodCSV(fileToRead, parentProcessID, parentTimestampMillis);
        }
        return datapoints;
    }


    private EvolutionDatapoint parseEvolutionCSV(File fileToRead, String parentProcessID, String parentTimestampMillis) {
        EvolutionDatapoint datapoint = null;

        List<List<String>> rowData = new ArrayList<>();
        try (BufferedReader bufferedReader = new BufferedReader(new FileReader(fileToRead))) {
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                rowData.add(List.of(line.split(",")));
            }
        }
        catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        } ;


        //datapoint = new EvolutionDatapoint(parentProcessID, Long.parseLong(parentTimestampMillis), );
        return datapoint;
    }

    /**
     * This method returns a list of JoularJXDatapoints from all CSV files in a given directory.
     *
     * These should remain sorted in order of timestamp, with each CSV being pre-sorted (I think?) by timestamp
     *
     * @param csvDirectory The directory to read CSV files from.
     * @return A list of JoularJXDatapoints from the directory.
     */
    public List<JoularJXDatapoint> parseAllCSVFiles(Path csvDirectory) {
        List<JoularJXDatapoint> datapoints = new java.util.ArrayList<>(List.of());

        for (File file : Objects.requireNonNull(csvDirectory.toFile().listFiles())) {
            datapoints.addAll(parseCSV(file));
        }
        return datapoints;
    }
}
