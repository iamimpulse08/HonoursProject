package S3112824.model.joularJX.models;

import java.nio.file.Path;

public class EvolutionDatapoint extends GenericDatapoint {

    public EvolutionDatapoint(long parentProcessID, long parentProcessTimestampMillis, Path originalFilePath) {
        super(parentProcessID, parentProcessTimestampMillis, originalFilePath);
    }
    public long getTimestampMillis() {
        return timestampMillis;
    }
}
