package S3112824;

import com.fasterxml.jackson.databind.MappingIterator;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Deduplicator {

    private static final String[] schema = {
            "timestamp",
            "threadName",
            "methodName",
            "powerValue",
            "measurementUnit"};


    public Deduplicator() {

    }


    public void sift(String fileDirectory, String fileTimestamp) throws IOException {
        Path filePath = Paths.get(fileDirectory, fileTimestamp + ".csv" );

        CsvSchema schema = CsvSchema.emptySchema().withHeader();
        CsvMapper csvMapper = new CsvMapper();
        List<Map<String, String>> data = new ArrayList<>();

        MappingIterator<Map<String, String>> keyValuePairIterator = csvMapper
                .readerFor(Map.class)
                .with(schema)
                .readValues(filePath.toFile());

        data = keyValuePairIterator.readAll();


    }
}
