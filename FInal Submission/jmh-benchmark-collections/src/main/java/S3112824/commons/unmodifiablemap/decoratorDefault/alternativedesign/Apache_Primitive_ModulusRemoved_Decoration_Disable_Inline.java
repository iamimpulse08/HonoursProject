package S3112824.commons.unmodifiablemap.decoratorDefault.alternativedesign;

import S3112824.commons.unmodifiablemap.decoratorDefault.Pregen_Modulus_PrimitiveDecoratedUnmodifiableOrderedMap;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.CompilerControl;
import org.openjdk.jmh.annotations.OperationsPerInvocation;
import org.openjdk.jmh.infra.Blackhole;

public class Apache_Primitive_ModulusRemoved_Decoration_Disable_Inline extends Pregen_Modulus_PrimitiveDecoratedUnmodifiableOrderedMap {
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
            blackhole.consume(unmodifiableMap.get(pregeneratedModulusLookupIndexes[i]));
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
}
