package S3112824.commons.unmodifiablemap.decoratorRemoved;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.OperationsPerInvocation;
import org.openjdk.jmh.infra.Blackhole;

public class Commons_Removed_Decorator_Additional_Operations extends UnmodifiableOrderedMapBenchmarkDoublyLinked{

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
// TODO : The below operations were implemented incorrectly when measuring over 10 hours....


/*    @Benchmark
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
    }*/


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

    // Below is the lastKey, nextKey, firstKey, previousKey operations

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    public void decoratedLastKeySequentialAccess(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {
            blackhole.consume(unmodifiableMap.lastKey());
        }
    }

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    public void decoratedFirstKeySequentialAccess(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {
            blackhole.consume(unmodifiableMap.firstKey());
        }
    }

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    public void decoratedNextKeySequentialAccess(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {
            blackhole.consume(unmodifiableMap.nextKey(i % datasetSize));
        }
    }

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    public void decoratedPreviousKeySequentialAccess(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {
            blackhole.consume(unmodifiableMap.previousKey(i % datasetSize));
        }
    }
}
