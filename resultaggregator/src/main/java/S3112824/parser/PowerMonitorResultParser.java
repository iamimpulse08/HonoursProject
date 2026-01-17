package S3112824.parser;

import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.MappingIterator;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.s3112824.aggregator.model.MeasurementResultDatapoint;
import com.s3112824.aggregator.model.PowerMonitorDataPoint;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class PowerMonitorResultParser implements ResultParser {

    /**
     * This method returns a list of PowerMonitorDataPoint objects from a single CSV file.
     * @param csvLocation
     * @return
     */
    private List<PowerMonitorDataPoint> parseSingleCSV(Path csvLocation) {
        CsvMapper csvMapper = CsvMapper.builder().enable(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES).build();
        csvMapper.registerModule(new JavaTimeModule());

        CsvSchema schema = CsvSchema.emptySchema().withHeader();

        try {
            MappingIterator<PowerMonitorDataPoint> iterator = csvMapper
                    .readerFor(PowerMonitorDataPoint.class)
                    .with(schema)
                    .readValues(csvLocation.toFile());
            return iterator.readAll();
        }
        catch (IOException e) {
            throw new RuntimeException("Failed to parse CSV file: " + csvLocation, e);
        }
    }

    public List<MeasurementResultDatapoint> parseOutputFileToListOfRespectiveObjects(String timestamp, Path filePath, boolean filterOnlyEnergyPer) {

        // ensuring it's not filtered and contains energy_per_method (J)
        String fileName = String.valueOf(filePath.getFileName());

        if (filterOnlyEnergyPer) {
            if (!(fileName.contains("energy_per_method") && !fileName.contains("filtered"))) {
                // return empty if the file is filtered or doesn't contain energy_per_method.
                return List.of();
            }
        }

        List<PowerMonitorDataPoint> dataPoints = parseSingleCSV(filePath);;


        // this should be a "power_per_method" csv file, and shouldn't contain any filtered data.
        // this should de-duplicate any readings, cutting the size down significantly, removes duplicates (by adding to a set), with .equals overwrite for pm.
        //Set<PowerMonitorDataPoint> powerMonitorDataPointsSet = new LinkedHashSet<>(parseSingleCSV(filePath)); // ~43k entries

        Set<PowerMonitorDataPoint> powerMonitorDataPointsSet = new TreeSet<>(dataPoints); // ordered, but does not remove duplicates.

        // todo sorting algorithm

        // ~12k entries, ~66% of datapoints are duplicated.
        return new ArrayList<>(powerMonitorDataPointsSet);
    }
        /*
         due to the prevalence of potential duplicates within power monitor data, due to the measurement interval,
         the average power, min power, max power will be taken from methods (from the stack trace irrespective of threads)
          - the reason why is that the workload is phased, and LibreHardwareMonitors are taken independently at different time cycles

          So given the following data:
            SystemTime	Time	ThreadName	Method	Value	Unit
            1767168754037.00	2025/12/31T08:12:34-037	jmh.GuavaCollections.ImmutableMapBuilderSameObject-jmh-worker-3	com.google.common.collect.RegularImmutableMap.fromEntryArrayCheckingBucketOverflow	4.97933	W
            1767168754037.00	2025/12/31T08:12:34-037	jmh.GuavaCollections.ImmutableMapBuilderSameObject-jmh-worker-2	com.google.common.collect.RegularImmutableMap.fromEntryArrayCheckingBucketOverflow	4.8015	W
            1767168754037.00	2025/12/31T08:12:34-037	jmh.GuavaCollections.ImmutableMapBuilderSameObject-jmh-worker-4	com.google.cpommon.collect.RegularImmutableMap.fromEntryArrayCheckingBucketOverflow	4.85	W
            1767168754037.00	2025/12/31T08:12:34-037	jmh.GuavaCollections.ImmutableMapBuilderSameObject-jmh-worker-3	com.google.common.collect.ImmutableMapEntry.createEntryArray	0.10162	W


            These methods will be grouped, then the average across "fromEntryArrayCheckingBucketOverflow" will be taken, min, max too.

            Furthermore, omit either: Thread Name: "PowerMeasurementCollector", or "java.lang.Thread.getStackTrace", as they are irrelevant and should contribute nothing to overall statistical significance.
            Moreover, omit: Thread Name: "JFR Periodic Tasks"


            So then we have two entries remaining:
                - createEntryArray, 0.10, W
                - fromEntryArrayCheckingBucketOverflow, 4.8X, W

                -> Create an object of these remaining entries


            Associate these with JFR events later (?)

            E.g.
            Create an intermediate data structure to hold onto the list of Power Monitor events and the JFR event associated with this at the specific time window/interval (+ or -) an offset (?).

            So it would look a little like this:

            ResultOverlap {
            Event JFR event: FlightRecorderDataPoint // JFR Event // List<FlightRecorderDataPoint>
            TimestampMillis: Long
            PowerMonitorEvents: List<PowerMonitorDataPoint>
            }

            I think at this point I'd need to look at a debug result to see what I can do with this data beyond this point;
             because it's effectively pure speculation as I have not yet seen JFR data as a CSV.

        */

    // TODO Implement Method fully.
}
