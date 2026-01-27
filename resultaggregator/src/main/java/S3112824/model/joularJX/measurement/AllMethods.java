package S3112824.model.joularJX.measurement;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AllMethods extends Datapoint {


    long processId;
    long fileTimestampMillis;

    AllMethods(List<String> methodNames, BigDecimal powerConsumptionJoules, String fileName) {
        super(methodNames, powerConsumptionJoules);

        String[] fileNameParts = fileName.split("-");
        processId = Long.parseLong(fileNameParts[1]);
        fileTimestampMillis = Long.parseLong(fileNameParts[2]);
    }

    public long getProcessId() {
        return processId;
    }

    public long getFileTimestampMillis() {
        return fileTimestampMillis;
    }
}
