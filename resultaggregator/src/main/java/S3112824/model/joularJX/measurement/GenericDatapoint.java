package S3112824.model.joularJX.measurement;

import java.math.BigDecimal;

public abstract class GenericDatapoint extends JoularJXDatapoint {

    /**
     * The timestamp associated with the datapoint, derived from either the file name, or internal CSV values
     * based upon whether the file has a digit in the 3rd position of the file name.
     */
    protected String methodName;
    protected long timestampMillis;

    public GenericDatapoint(long processID, long parentProcessTimestampMillis, String methodName, long timestampMillis) {
        super(processID, parentProcessTimestampMillis);
    }

    public String getMethodName() {
        return methodName;
    }
}
