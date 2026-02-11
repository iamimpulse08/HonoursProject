package S3112824.commons.unmodifiablemap.decoratorRemoved;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.OperationsPerInvocation;
import org.openjdk.jmh.infra.Blackhole;

public class Commons_Removed_Decorator_next_simpleOps_No_Integer_Reassign extends UnmodifiableOrderedMapBenchmarkDoublyLinked {

    // Below is the lastKey, nextKey, firstKey, previousKey operations

/*    @Benchmark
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
    }*/

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    //@CompilerControl(CompilerControl.Mode.INLINE)
    public void nextKeySequentialAccess(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {
            blackhole.consume(unmodifiableMap.nextKey(i % datasetSize));
        }
    }

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    //@CompilerControl(CompilerControl.Mode.INLINE)
    public void previousKeySequentialAccess(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {;
            blackhole.consume(unmodifiableMap.previousKey(i % datasetSize));
        }
    }

}
