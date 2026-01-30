package S3112824.model.joularJX.measurement;

import java.math.BigDecimal;

public class TotalDatapoint extends JoularJXDatapoint{
    public TotalDatapoint(long processID, long parentProcessTimestampMillis, BigDecimal powerValue) {
        super(processID, parentProcessTimestampMillis);
        this.powerValue = powerValue;
    }
}
