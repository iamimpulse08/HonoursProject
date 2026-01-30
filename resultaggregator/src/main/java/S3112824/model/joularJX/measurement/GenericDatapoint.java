package S3112824.model.joularJX.measurement;

import java.math.BigDecimal;
import java.nio.file.Path;

public abstract class GenericDatapoint extends JoularJXDatapoint {

    /**
     * The timestamp associated with the datapoint, derived from either the file name, or internal CSV values
     * based upon whether the file has a digit in the 3rd position of the file name.
     */
    protected String methodName;
    protected long timestampMillis;

    public GenericDatapoint(long parentProcessID, long parentProcessTimestampMillis, Path pathToOriginalFile) {
        super(parentProcessID, parentProcessTimestampMillis, pathToOriginalFile);

        try {
            this.methodName = pathToOriginalFile.getFileName().toString().split("-")[2];
            this.timestampMillis = Long.parseLong(pathToOriginalFile.getFileName().toString().split("-")[1]);
        }
        catch (Exception e) {
            e.printStackTrace();
        }


    }

    public String getMethodName() {
        return methodName;
    }

    public long getTimestampMillis() {
        return timestampMillis;
    }

    public void setTimestampMillis(long timestampMillis) {
        this.timestampMillis = timestampMillis;
    }

    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }
}
