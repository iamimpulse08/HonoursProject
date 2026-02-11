package S3112824.commons.unmodifiablemap.decoratorDefault;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.CompilerControl;
import org.openjdk.jmh.annotations.OperationsPerInvocation;
import org.openjdk.jmh.infra.Blackhole;

public class Commons_Decorated_next_prev_last_first extends DecoratedUnmodifiableOrderedMapBenchmark {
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
        Integer nextKey;
        for (int i = 0; i < operationsPerInvocation; i++) {
            nextKey = unmodifiableMap.nextKey(i % datasetSize);
            blackhole.consume(nextKey);
        }
    }

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    //@CompilerControl(CompilerControl.Mode.INLINE)
    public void previousKeySequentialAccess(Blackhole blackhole) {
        Integer previousKey; // extremely interesting interaction can be observed here (?)
        for (int i = 0; i < operationsPerInvocation; i++) {
            previousKey = unmodifiableMap.previousKey(i % datasetSize);
            blackhole.consume(previousKey);
        }
    }
}
