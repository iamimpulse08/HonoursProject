package S3112824.model.joularJX;

import S3112824.model.PowerMonitorDataPoint;
import S3112824.model.joularJX.measurement.AllMethods;
import S3112824.model.joularJX.measurement.Datapoint;
import S3112824.model.joularJX.measurement.JoularJXCallTree;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.MappingIterator;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

public class JoularCSVParser {


    public enum joularJXFileType {
        ALL_METHODS("ALL_METHODS", AllMethods.class),
        CALL_TREE("CALL_TREE", JoularJXCallTree.class),
        ;

        joularJXFileType(String allMethods, Class<?> allMethodsClass) {

        }
    }

    /**
     * This method returns a list of PowerMonitorDataPoint objects from a single CSV file.
     * @param csvLocation
     * @return
     */
    private List<PowerMonitorDataPoint> parseSingleDirectory(Path csvLocation) {

        CsvMapper csvMapper = CsvMapper.builder().enable(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES).build();
        csvMapper.registerModule(new JavaTimeModule());

        CsvSchema schema = CsvSchema.emptySchema().withHeader();

        try {
            MappingIterator<PowerMonitorDataPoint> iterator = csvMapper
                    .readerFor(Datapoint.class)
                    .with(schema)
                    .readValues(csvLocation.toFile());
            return iterator.readAll();
        }
        catch (IOException e) {
            throw new RuntimeException("Failed to parse CSV file: " + csvLocation, e);
        }
    }

    private List<Datapoint> parseCSV(File fileToRead, joularJXFileType fileType) {
        List<Datapoint> datapoints = List.of();

        switch (fileType) {
            case CALL_TREE -> {
                // PARSE INTO SPECIFIC OBJECT
            }
            case ALL_METHODS -> {

            }
        }


        CsvMapper csvMapper = CsvMapper.builder().enable(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES).build();
        csvMapper.registerModule(new JavaTimeModule());

        // TODO Implement schema logic
        CsvSchema.Builder schema = CsvSchema.builder();



        return datapoints;

    }

    /**
     * This method returns a list of JoularJXDatapoints from all CSV files in a given directory.
     *
     * These should remain sorted in order of timestamp, with each CSV being pre-sorted (I think?) by timestamp
     *
     * @param csvDirectory The directory to read CSV files from.
     * @param fileType The type of JoularJXDatapoint to parse.
     * @return A list of JoularJXDatapoints from the directory.
     */
    public List<Datapoint> parseAllCSVFiles(Path csvDirectory, joularJXFileType fileType) {
        List<Datapoint> datapoints = new java.util.ArrayList<>(List.of());

        for (File file : Objects.requireNonNull(csvDirectory.toFile().listFiles())) {
            datapoints.addAll(parseCSV(file, fileType));
        }
        return datapoints;
    }
}
