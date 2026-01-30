package S3112824.model.joularJX.measurement;

import java.math.BigDecimal;
import java.util.Map;

public class EvolutionDatapoint extends GenericDatapoint {

    public EvolutionDatapoint(long processID, long parentProcessTimestampMillis, String methodName, long timestampMillis) {
        super(processID, parentProcessTimestampMillis, methodName, timestampMillis);
    }
    public long getTimestampMillis() {
        return timestampMillis;
    }
}
