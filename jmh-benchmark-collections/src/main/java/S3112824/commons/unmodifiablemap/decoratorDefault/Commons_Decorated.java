package S3112824.commons.unmodifiablemap.decoratorDefault;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.OperationsPerInvocation;
import org.openjdk.jmh.infra.Blackhole;

public class Commons_Decorated extends DecoratedUnmodifiableOrderedMapBenchmark {
    /*
    Independent number of operations to map size required (?)
    Load JSON data separately (?)

    TODO : State explicitly that warmup iterations are required.
     */
    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    public void decoratedGetRandomAccess(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {
            blackhole.consume(unmodifiableMap.get(pregeneratedLookupIndexes[i]));
        }
    }

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    public void decoratedGetSequentialAccess(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {
            blackhole.consume(unmodifiableMap.get(i % datasetSize));
        }
    }

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    public void decoratedEntrySet(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) { // fixed 100 for testing, iterates over 100k elements 100 times..
            blackhole.consume(unmodifiableMap.entrySet());
        }
    }

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    public void decoratedKeySet(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {
            blackhole.consume(unmodifiableMap.keySet());
        }
    }

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    public void decoratedValues(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {
            blackhole.consume(unmodifiableMap.values());
        }
    }

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    public void decoratedNextKeyRandomAccess(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {
            blackhole.consume(unmodifiableMap.nextKey(pregeneratedLookupIndexes[i]));
        }
    }

    // TODO IMPLEMENT THE BELOW OPERATION WITHIN COMMONS
    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    public void decoratedPreviousKeyRandomAccess(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {
            blackhole.consume(unmodifiableMap.previousKey(pregeneratedLookupIndexes[i]));
        }
    }


    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    public void decoratedContainsKeySequentialAccess(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {
            blackhole.consume(unmodifiableMap.containsKey(i % datasetSize));
        }
    }

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    public void decoratedContainsKeyRandomAccess(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {
            blackhole.consume(unmodifiableMap.containsKey(pregeneratedLookupIndexes[i]));
        }
    }
}
