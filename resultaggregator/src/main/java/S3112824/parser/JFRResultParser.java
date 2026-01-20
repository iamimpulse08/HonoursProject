package S3112824.parser;

import S3112824.model.FlightRecorderDataPoint;
import S3112824.model.MeasurementResultDatapoint;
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
            List<FlightRecorderDataPoint> datapointsList = new ArrayList<>();
            while(recording.hasMoreEvents()) {
                RecordedEvent event = recording.readEvent();

                // takes a lot of processing time at the beginning, continue over for debugging.
                if (
                        event.getEventType().getName().equals("jdk.ActiveSetting")
                                || event.getEventType().getName().equals("jdk.NativeMethodSample")
                                || event.getEventType().getName().equals("jdk.JavaMonitorWait")
                                || event.getEventType().getName().equals("jdk.JavaMonitorEnter")
                                || event.getEventType().getName().equals("jdk.ExecutionSample")
                                || event.getEventType().getName().equals("jdk.Compilation")
                                || event.getEventType().getName().equals("jdk.Deoptimization")
                                || event.getEventType().getName().equals("jdk.CompilerPhase")
                                || event.getEventType().getName().equals("jdk.CompilerStatistics")
                )
                {
                    continue;
                }

                FlightRecorderDataPoint recordingDTO = new FlightRecorderDataPoint(event, timestamp);
                datapointsList.add(recordingDTO);
            }

            // basically reducing the .equals checks between adding all operations, and in theory JIT might realise this can be optimised (?)
            // because it's doing add operations all at once, and then doing add operations (which compares objects on their .equals, which is largely in-efficient)
            datapointsSet.addAll(datapointsList);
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
