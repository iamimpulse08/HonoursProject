package S3112824.parents.interfaces;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.OperationsPerInvocation;
import org.openjdk.jmh.infra.Blackhole;

import static S3112824.parents.JMHBenchmark.operationsPerInvocation;

public interface HeavyWeightLinkedMapOperations {

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    void previousKeySequentialAccess(Blackhole blackhole);

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    void nextKeySequentialAccess(Blackhole blackhole);
}
