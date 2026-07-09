package S3112824.model.joularJX.models;

public class JMHMethodResult {

    final String className;
    final String methodName;
    long methodStartTime;
    long methodEndTime;
    long methodDurationMillis;
    String measurementUnit;
    final double operationScore;

    // benchmark parameters
    final long forks;
    final long datasetSize;
    final boolean jitEnabled;
    final long warmupIterations;
    final long measurementIterations;
    final long threads;
    final long warmupTime;
    final long measurementTime;
    final String mode;

    public JMHMethodResult(String className, String methodName, double operationScore, BenchmarkParameters benchmarkParameters) {
        this.className = className;
        this.methodName = methodName;
        this.operationScore = operationScore;
        this.forks = benchmarkParameters.getForks();
        this.datasetSize = benchmarkParameters.getDatasetSize();
        this.jitEnabled = benchmarkParameters.isJitEnabled();
        this.warmupIterations = benchmarkParameters.getWarmupIterations();
        this.measurementIterations = benchmarkParameters.getMeasurementIterations();
        this.threads = benchmarkParameters.getThreads();
        this.warmupTime = benchmarkParameters.getWarmupTime();
        this.measurementTime = benchmarkParameters.getMeasurementTime();
        this.mode = benchmarkParameters.getMode();

    }


    @Override
    public String toString() {
        return methodName + "-" + methodStartTime + "-" + methodEndTime+ "-" + methodDurationMillis;
    }

    public String getMethodName() {
        return methodName;
    }

    public long getMethodStartTime() {
        return methodStartTime;
    }

    public void setMethodStartTime(long methodStartTime) {
        this.methodStartTime = methodStartTime;
    }

    public long getMethodEndTime() {
        return methodEndTime;
    }

    public void setMethodEndTime(long methodEndTime) {
        this.methodEndTime = methodEndTime;
    }

    public long getMethodDurationMillis() {
        return methodDurationMillis;
    }

    public void setMethodDurationMillis(long methodDurationMillis) {
        this.methodDurationMillis = methodDurationMillis;
    }

    public String getMeasurementUnit() {
        return measurementUnit;
    }

    public void setMeasurementUnit(String measurementUnit) {
        this.measurementUnit = measurementUnit;
    }

    public String getClassName() {
        return className;
    }

    public double getOperationScore() {
        return operationScore;
    }

    public long getForks() {
        return forks;
    }

    public long getDatasetSize() {
        return datasetSize;
    }

    public boolean isJitEnabled() {
        return jitEnabled;
    }

    public long getWarmupIterations() {
        return warmupIterations;
    }

    public long getMeasurementIterations() {
        return measurementIterations;
    }

    public long getThreads() {
        return threads;
    }

    public long getWarmupTime() {
        return warmupTime;
    }

    public long getMeasurementTime() {
        return measurementTime;
    }

    public String getMode() {
        return mode;
    }
}
