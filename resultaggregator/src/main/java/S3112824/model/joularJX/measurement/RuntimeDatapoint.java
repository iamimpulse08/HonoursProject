package S3112824.model.joularJX.measurement;

import java.math.BigDecimal;
import java.nio.file.Path;

/**
 * This class has a timestampMillis inherited from GenericDatapoint, which is derived from the file name.
 */
public class RuntimeDatapoint extends GenericDatapoint {

    /**
     * Constructor
      * @param processID
     * @param parentProcessTimestampMillis
     */
    public RuntimeDatapoint(long processID, long parentProcessTimestampMillis, Path originalFileName) {
        super(processID, parentProcessTimestampMillis, originalFileName);
    }
}
