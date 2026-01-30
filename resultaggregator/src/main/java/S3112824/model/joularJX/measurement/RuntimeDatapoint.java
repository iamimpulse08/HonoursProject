package S3112824.model.joularJX.measurement;

import java.math.BigDecimal;

/**
 * This class has a timestampMillis inherited from GenericDatapoint, which is derived from the file name.
 */
public class RuntimeDatapoint extends GenericDatapoint {

    /**
     * Constructor
      * @param processID
     * @param parentProcessTimestampMillis
     */
    public RuntimeDatapoint(long processID, long parentProcessTimestampMillis, long timestampMillis, String methodName,BigDecimal powerValue) {
        super(processID, parentProcessTimestampMillis, methodName, timestampMillis);
        this.timestampMillis = timestampMillis;
        this.powerValue = powerValue;
    }
}
