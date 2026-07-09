package S3112824.model.joularJX.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.openjdk.jmh.results.IterationResult;
import org.openjdk.jmh.results.RunResult;

import java.util.Arrays;
import java.util.Collection;

public class BenchmarkParameters {

    /**
     * Internal name of the benchmark to output alongside local files for the benchmark
     */
    String benchmarkName;
    /**
     * What is it we're actually benchmarking? What is the expected behaviour of the benchmark? Does it perform operations in O(N), O(1)?
     */
    String benchmarkDescription;
    String datasetName;
    String timestamp;
    Class<?> benchmarkClass;

    String jvmArgs;
    /**
     * Run 0, Run 1, Run 2, etc.
     */
    @JsonIgnore
    int runCount;


    /**
     * The timestamp of the JMH result file, which is used to identify the benchmark run.
     * There is a primary timestamp, which matches the timestamp of the directory containing the JMH result files.
     * However, the benchmark-core class executes multiple iterations of JMH, resulting in multiple JMH result files, with different timestamps.
     */
    String jmhResultSubTimestamp;

    @JsonIgnore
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
    String mode;
    String timeUnit;
    boolean warmupPerformed;
    boolean jitEnabled;


    public BenchmarkParameters() {}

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

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public String getTimeUnit() {
        return timeUnit;
    }

    public void setTimeUnit(String timeUnit) {
        this.timeUnit = timeUnit;
    }

    public long getWarmupTime() {
        return warmupTime;
    }

    public void setWarmupTime(long warmupTime) {
        this.warmupTime = warmupTime;
    }

    public long getMeasurementTime() {
        return measurementTime;
    }

    public void setMeasurementTime(long measurementTime) {
        this.measurementTime = measurementTime;
    }

    public long getOverallBenchmarkRunTime() {
        return overallBenchmarkRunTime;
    }

    public void setOverallBenchmarkRunTime(long overallBenchmarkRunTime) {
        this.overallBenchmarkRunTime = overallBenchmarkRunTime;
    }

    public long getMeanBenchmarkRunTime() {
        return meanBenchmarkRunTime;
    }

    public void setMeanBenchmarkRunTime(long meanBenchmarkRunTime) {
        this.meanBenchmarkRunTime = meanBenchmarkRunTime;
    }

    public Collection<RunResult> getAllJMHResults() {
        return allJMHResults;
    }

    public void setAllJMHResults(Collection<RunResult> allJMHResults) {
        this.allJMHResults = allJMHResults;
    }

    public boolean getWarmupPerformed() {
        return warmupPerformed;
    }

    public void setWarmupPerformed(boolean warmupPerformed) {
        this.warmupPerformed = warmupPerformed;
    }

    public String getBenchmarkDescription() {
        return benchmarkDescription;
    }

    public void setBenchmarkDescription(String benchmarkDescription) {
        this.benchmarkDescription = benchmarkDescription;
    }

    public Class<?> getBenchmarkClass() {
        return benchmarkClass;
    }

    public void setBenchmarkClass(Class<?> benchmarkClass) {
        this.benchmarkClass = benchmarkClass;
    }

    public String getJvmArgs() {
        return jvmArgs;
    }

    public void setJvmArgs(String jvmArgs) {
        this.jvmArgs = jvmArgs;
    }

    public int getRunCount() {
        return runCount;
    }

    public void setRunCount(int runCount) {
        this.runCount = runCount;
    }

    public boolean isJitEnabled() {
        return jitEnabled;
    }

    public void setJitEnabled(boolean jitEnabled) {
        this.jitEnabled = jitEnabled;
    }
    
    
}
