package S3112824.commons.unmodifiablemap.decoratorDefault;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.CompilerControl;
import org.openjdk.jmh.annotations.OperationsPerInvocation;
import org.openjdk.jmh.infra.Blackhole;

public class Commons_Decorated_Jit_Disable_Inline_Primitive extends PrimitiveDecoratedUnmodifiableOrderedMap {
    /*
    Independent number of operations to map size required (?)
    Load JSON data separately (?)

    TODO : State explicitly that warmup iterations are required.


    I % datasetSize returns the remainder, e.g. 0 / 50k = 0, 1 / 50k = 1, 200k / 50k = 0, etc.
    This is optimised by JIT by default despite the blackhole, because the blackhole explicitly only uses the return value.
    If I wanted this to be computed, a state method would be required, e.g. defining A and B separately rather than defining fun(a+b), known as constant folding.
     */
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
    public void values(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {
            blackhole.consume(unmodifiableMap.values());
        }
    }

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

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    @CompilerControl(CompilerControl.Mode.DONT_INLINE)
    public void nextKeySequentialAccess(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {
            blackhole.consume(unmodifiableMap.nextKey(i % datasetSize));
        }
    }

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    @CompilerControl(CompilerControl.Mode.DONT_INLINE)
    public void nextKeyRandomAccess(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {
            blackhole.consume(unmodifiableMap.nextKey(pregeneratedLookupIndexes[i]));
        }
    }

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    @CompilerControl(CompilerControl.Mode.DONT_INLINE)
    public void previousKeySequentialAccess(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {
            blackhole.consume(unmodifiableMap.previousKey(i % datasetSize));
        }
    }

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    @CompilerControl(CompilerControl.Mode.DONT_INLINE)
    public void previousKeyRandomAccess(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {
            blackhole.consume(unmodifiableMap.previousKey(pregeneratedLookupIndexes[i]));
        }
    }
}
