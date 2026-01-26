package S3112824.commons.unmodifiablemap.decoratorDefault;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.OperationsPerInvocation;
import org.openjdk.jmh.infra.Blackhole;

import java.io.IOException;

public class mapContainsKeySequentialAccess extends BaseUnmodifiableOrderedMapBenchmark {
    @Override
    public void setup() throws IOException {
        super.setup();
    }

    @Benchmark
    @OperationsPerInvocation(1)
    public void mapContainsKeySequentialAccess(Blackhole blackhole) {
        for (int i = 0; i < mapSize; i++) {
            blackhole.consume(unmodifiableMap.containsKey(i));
        }
    }


}
