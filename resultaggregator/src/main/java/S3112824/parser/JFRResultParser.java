package S3112824.parser;

import com.s3112824.aggregator.model.FlightRecorderDataPoint;
import com.s3112824.aggregator.model.MeasurementResultDatapoint;
import jdk.jfr.consumer.RecordedEvent;
import jdk.jfr.consumer.RecordingFile;

import java.nio.file.Path;
import java.util.*;

public class JFRResultParser implements ResultParser {
    @Override
    public List<MeasurementResultDatapoint> parseOutputFileToListOfRespectiveObjects(String timestamp, Path filePath, boolean filterOnlyEnergyPer) {

        List<MeasurementResultDatapoint> flightRecorderDatapoints = new ArrayList<>();

        try (RecordingFile recording = new RecordingFile(filePath)) {
            // reads the event, ensuring it's not null, then finally 'increments' the event in question.

            // create local set to remove duplicates, seen 500k events after a major data generation change.
            Set<FlightRecorderDataPoint> datapointsSet = new TreeSet<>(Comparator.comparing(FlightRecorderDataPoint::getTimestampMillis));
            while(recording.hasMoreEvents()) {
                RecordedEvent event = recording.readEvent();

                // takes a lot of processing time at the beginning, continue over for debugging.
                if (event.getEventType().getName().equals("jdk.ActiveSetting")) {
                    continue;
                }

                FlightRecorderDataPoint recordingDTO = new FlightRecorderDataPoint(event, timestamp);
                datapointsSet.add(recordingDTO);
            }

            flightRecorderDatapoints.addAll(datapointsSet);

            if (flightRecorderDatapoints.isEmpty()) {
                return List.of(); // return an empty list if nothing was constructed.
            }

        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return flightRecorderDatapoints;
    }
}
