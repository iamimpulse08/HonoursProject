package S3112824.parents.interfaces;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.OperationsPerInvocation;
import org.openjdk.jmh.infra.Blackhole;

import static S3112824.parents.JMHBenchmark.operationsPerInvocation;

public interface MapOperations {

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    void getRandomAccess(Blackhole blackhole);

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    void getSequentialAccess(Blackhole blackhole);

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    void entrySet(Blackhole blackhole);

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    void keySet(Blackhole blackhole);

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    void values(Blackhole blackhole);

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    void containsKeySequentialAccess(Blackhole blackhole);

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    void containsKeyRandomAccess(Blackhole blackhole);
}
