package S3112824.commons.unmodifiablemap;

import S3112824.parents.JMHBenchmark;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.OperationsPerInvocation;
import org.openjdk.jmh.infra.Blackhole;

import java.io.IOException;

public class mapSequentialAccess extends UnmodifiableMapBenchmark {

    @Override
    public void setup() throws IOException {
        super.setup();
    }

    @Benchmark
    @OperationsPerInvocation(1)
    public void mapSequentialAccess(Blackhole blackhole) {
        for (int i = 0; i < mapSize; i++) {
            blackhole.consume(unmodifiableMap.get(i));
        }
    }
}
