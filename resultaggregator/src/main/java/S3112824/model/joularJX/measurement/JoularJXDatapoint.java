package S3112824.model.joularJX.measurement;

import java.math.BigDecimal;
import java.nio.file.Path;

public abstract class JoularJXDatapoint {

    protected long processID;
    protected long parentProcessID;
    protected long parentProcessTimestampMillis;
    protected BigDecimal powerValue;
    protected boolean isMeasurementJoules;
    protected Path pathToOriginalFile;
    protected boolean filtered;
    protected boolean isFromTotalFile;

    public JoularJXDatapoint(long parentProcessID, long parentProcessTimestampMillis, Path pathToOriginalFile) {
        this.parentProcessID = parentProcessID;
        this.parentProcessTimestampMillis = parentProcessTimestampMillis;
        this.pathToOriginalFile = pathToOriginalFile;
        this.filtered = pathToOriginalFile.getFileName().toString().contains("filtered");

        Path parentPath = pathToOriginalFile.getParent();

        while (parentPath != null && !parentPath.toString().equalsIgnoreCase("total")) {
            parentPath = parentPath.getParent();
        }

        if (parentPath != null) {
            isFromTotalFile = true;
        }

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

    public Path getPathToOriginalFile() {
        return pathToOriginalFile;
    }

    public void setProcessID(long processID) {
        this.processID = processID;
    }

    public void setPowerValue(BigDecimal powerValue) {
        this.powerValue = powerValue;
    }

    public long getParentProcessID() {
        return parentProcessID;
    }

    public void setFiltered(boolean b) {
        this.filtered = b;
    }

    public boolean isFiltered() {
        return filtered;
    }

}
