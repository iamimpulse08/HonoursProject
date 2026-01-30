package S3112824.model.joularJX.measurement;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.Map;

public class EvolutionDatapoint extends GenericDatapoint {

    public EvolutionDatapoint(long parentProcessID, long parentProcessTimestampMillis, Path originalFilePath) {
        super(parentProcessID, parentProcessTimestampMillis, originalFilePath);
    }
    public long getTimestampMillis() {
        return timestampMillis;
    }
}
