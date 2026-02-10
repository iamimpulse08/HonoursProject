package S3112824.model.joularJX.models;

import org.openjdk.jmh.results.Result;
import org.openjdk.jmh.results.RunResult;

import java.util.Collection;

public class BenchmarkParameter {

    /**
     * Internal name of the benchmark to output alongside local files for the benchmark
     */
    String benchmarkName;
    String datasetName;
    String timestamp;
    /**
     * The timestamp of the JMH result file, which is used to identify the benchmark run.
     * There is a primary timestamp, which matches the timestamp of the directory containing the JMH result files.
     * However, the benchmark-core class executes multiple iterations of JMH, resulting in multiple JMH result files, with different timestamps.
     */
    String jmhResultSubTimestamp;

    Collection<RunResult> allJMHResults;
    double score;

    /**
     * The time in milliseconds taken to complete the overall benchmark run.
     */
    long overallBenchmarkRunTime;
    long meanBenchmarkRunTime;



    long datasetSize;
    long operationsPerInvocation;
    long forks;
    long warmupIterations;
    long warmupTime;
    long measurementIterations;
    long measurementTime;
    long threads;
    long mode;
    long timeUnit;
    long warmupPerformed;


    BenchmarkParameter() {}

    public String getBenchmarkName() {
        return benchmarkName;
    }

    public void setBenchmarkName(String benchmarkName) {
        this.benchmarkName = benchmarkName;
    }

    public String getDatasetName() {
        return datasetName;
    }

    public void setDatasetName(String datasetName) {
        this.datasetName = datasetName;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getJmhResultSubTimestamp() {
        return jmhResultSubTimestamp;
    }

    public void setJmhResultSubTimestamp(String jmhResultSubTimestamp) {
        this.jmhResultSubTimestamp = jmhResultSubTimestamp;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public long getDatasetSize() {
        return datasetSize;
    }

    public void setDatasetSize(long datasetSize) {
        this.datasetSize = datasetSize;
    }

    public long getOperationsPerInvocation() {
        return operationsPerInvocation;
    }

    public void setOperationsPerInvocation(long operationsPerInvocation) {
        this.operationsPerInvocation = operationsPerInvocation;
    }

    public long getForks() {
        return forks;
    }

    public void setForks(long forks) {
        this.forks = forks;
    }

    public long getWarmupIterations() {
        return warmupIterations;
    }

    public void setWarmupIterations(long warmupIterations) {
        this.warmupIterations = warmupIterations;
    }

    public long getMeasurementIterations() {
        return measurementIterations;
    }

    public void setMeasurementIterations(long measurementIterations) {
        this.measurementIterations = measurementIterations;
    }

    public long getThreads() {
        return threads;
    }

    public void setThreads(long threads) {
        this.threads = threads;
    }

    public long getMode() {
        return mode;
    }

    public void setMode(long mode) {
        this.mode = mode;
    }

    public long getTimeUnit() {
        return timeUnit;
    }

    public void setTimeUnit(long timeUnit) {
        this.timeUnit = timeUnit;
    }
}
