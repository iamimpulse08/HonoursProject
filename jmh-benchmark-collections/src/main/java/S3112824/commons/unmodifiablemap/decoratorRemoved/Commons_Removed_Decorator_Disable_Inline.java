package S3112824.commons.unmodifiablemap.decoratorRemoved;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.CompilerControl;
import org.openjdk.jmh.annotations.OperationsPerInvocation;
import org.openjdk.jmh.infra.Blackhole;

// extends unmodifiableorderedmapbenchmark
public class Commons_Removed_Decorator_Disable_Inline extends UnmodifiableOrderedMapBenchmarkDoublyLinked {

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    @CompilerControl(CompilerControl.Mode.DONT_INLINE)
    public void getRandomAccess(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {
            blackhole.consume(unmodifiableMap.get(pregeneratedLookupIndexes[i]));
        }
    }

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    @CompilerControl(CompilerControl.Mode.DONT_INLINE)
    public void getSequentialAccess(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {
            blackhole.consume(unmodifiableMap.get(i % datasetSize));
        }
    }

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    @CompilerControl(CompilerControl.Mode.DONT_INLINE)
    public void entrySet(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {
            blackhole.consume(unmodifiableMap.entrySet());
        }
    }

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    @CompilerControl(CompilerControl.Mode.DONT_INLINE)
    public void keySet(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {
            blackhole.consume(unmodifiableMap.keySet());
        }
    }

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    @CompilerControl(CompilerControl.Mode.DONT_INLINE)
    public void values(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {
            blackhole.consume(unmodifiableMap.values());
        }
    }

/*    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    public void nextKeyRandomAccess(Blackhole blackhole) {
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
    @CompilerControl(CompilerControl.Mode.DONT_INLINE)
    public void containsKeySequentialAccess(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {
            blackhole.consume(unmodifiableMap.containsKey(i % datasetSize));
        }
    }

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    @CompilerControl(CompilerControl.Mode.DONT_INLINE)
    public void containsKeyRandomAccess(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {
            blackhole.consume(unmodifiableMap.containsKey(pregeneratedLookupIndexes[i]));
        }
    }

    // next key last key first key previous key

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    @CompilerControl(CompilerControl.Mode.DONT_INLINE)
    //@CompilerControl(CompilerControl.Mode.DONT_INLINE)
    public void lastKeySequentialAccess(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {
            blackhole.consume(unmodifiableMap.lastKey());
        }
    }

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    @CompilerControl(CompilerControl.Mode.DONT_INLINE)
    //@CompilerControl(CompilerControl.Mode.DONT_INLINE)
    public void firstKeySequentialAccess(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {
            blackhole.consume(unmodifiableMap.firstKey());
        }
    }

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    @CompilerControl(CompilerControl.Mode.DONT_INLINE)
    //@CompilerControl(CompilerControl.Mode.DONT_INLINE)
    public void nextKeySequentialAccess(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {
            blackhole.consume(unmodifiableMap.nextKey(i % datasetSize));
        }
    }

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    @CompilerControl(CompilerControl.Mode.DONT_INLINE)
    //@CompilerControl(CompilerControl.Mode.DONT_INLINE)
    public void previousKeySequentialAccess(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {
            blackhole.consume(unmodifiableMap.previousKey(i % datasetSize));
        }
    }
}
