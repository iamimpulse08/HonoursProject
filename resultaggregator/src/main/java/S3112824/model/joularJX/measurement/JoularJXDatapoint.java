package S3112824.model.joularJX.measurement;

import java.math.BigDecimal;

public abstract class JoularJXDatapoint {

    protected long processID;
    protected long parentProcessTimestampMillis;
    protected BigDecimal powerValue;
    protected boolean isMeasurementJoules;

    public JoularJXDatapoint(long processID, long parentProcessTimestampMillis) {
        this.processID = processID;
    }

    public long getProcessID() {
        return processID;
    }

    public long getParentProcessTimestampMillis() {
        return parentProcessTimestampMillis;
    }

    public BigDecimal getPowerValue() {
        return powerValue;
    }
}
