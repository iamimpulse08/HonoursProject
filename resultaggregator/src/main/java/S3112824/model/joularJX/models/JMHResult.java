package S3112824.model.joularJX.models;

import java.util.List;
import java.util.Map;

public class JMHResult {

    long startTime;
    long stopTime;
    String label;
    long methodIterationDurationMillis;
    String scoreUnit;
    Map<String, List<Double>> methodToOperationScore;


    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public long getStopTime() {
        return stopTime;
    }

    public void setStopTime(long stopTime) {
        this.stopTime = stopTime;
    }

    public long getMethodIterationDurationMillis() {
        return methodIterationDurationMillis;
    }

    public void setMethodIterationDurationMillis(long methodIterationDurationMillis) {
        this.methodIterationDurationMillis = methodIterationDurationMillis;
    }

    public String getScoreUnit() {
        return scoreUnit;
    }

    public void setScoreUnit(String scoreUnit) {
        this.scoreUnit = scoreUnit;
    }

    public Map<String, List<Double>> getMethodToOperationScore() {
        return methodToOperationScore;
    }

    public void setMethodToOperationScore(Map<String, List<Double>> methodToOperationScore) {
        this.methodToOperationScore = methodToOperationScore;
    }
}
