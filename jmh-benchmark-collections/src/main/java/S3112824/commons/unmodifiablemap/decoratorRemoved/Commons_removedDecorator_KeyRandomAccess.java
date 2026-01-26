package S3112824.commons.unmodifiablemap.decoratorRemoved;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.OperationsPerInvocation;
import org.openjdk.jmh.infra.Blackhole;

import java.io.IOException;

public class Commons_removedDecorator_KeyRandomAccess extends UnmodifiableOrderedMapBenchmark {

    @Override
    public void setup() throws IOException {
        super.setup();
    }

    @Benchmark
    @OperationsPerInvocation(1)
    public void mapContainsKeyRandomAccess(Blackhole blackhole) {
        for (int i = 0; i < mapSize; i++) {
            blackhole.consume(unmodifiableMap.containsKey(pregeneratedLookupIndexes[i]));
        }
    }
}
