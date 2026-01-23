package S3112824.commons.unmodifiablemap;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.OperationsPerInvocation;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.infra.Blackhole;

import java.io.IOException;
import java.util.Set;

public class UnmodifiableMapOperations extends UnmodifiableMapBenchmark {

    @Setup
    public void setup() throws IOException {
        super.setup();
    }

    /**
     * Used in "for each" operations going over maps of customers to ID's, for example (?)
     */
    @Benchmark
    public void unmodifiableMapEntrySet(Blackhole blackhole) {
       blackhole.consume(unmodifiableMap.entrySet());
    }

    @Benchmark
    public void unmodifiableMapValues(Blackhole blackhole) {
        blackhole.consume(unmodifiableMap.values());
    }

    @Benchmark
    public void unmodifiableMapKeySet(Blackhole blackhole) {
        Set<Integer> keySet = unmodifiableMap.keySet();
        blackhole.consume(keySet);
    }

    @Benchmark
    @OperationsPerInvocation(1)
    public void mapRandomAccess(Blackhole blackhole) {
        for (int i = 0; i < mapSize; i++) {
            blackhole.consume(unmodifiableMap.get(pregeneratedLookupIndexes[i]));
        }
    }

    @Benchmark
    @OperationsPerInvocation(1)
    public void mapSequentialAccess(Blackhole blackhole) {
        for (int i = 0; i < mapSize; i++) {
            blackhole.consume(unmodifiableMap.get(i));
        }
    }

    @Benchmark
    @OperationsPerInvocation(1)
    public void mapContainsKeyRandomAccess(Blackhole blackhole) {
        for (int i = 0; i < mapSize; i++) {
            blackhole.consume(unmodifiableMap.containsKey(pregeneratedLookupIndexes[i]));
        }
    }

    @Benchmark
    @OperationsPerInvocation(1)
    public void mapContainsKeySequentialAccess(Blackhole blackhole) {
        for (int i = 0; i < mapSize; i++) {
            blackhole.consume(unmodifiableMap.containsKey(i));
        }
    }

    @Benchmark
    @OperationsPerInvocation(1)
    public void mapContainsValueRandomAccess(Blackhole blackhole) {
        for (int i = 0; i < mapSize; i++) {
            blackhole.consume(unmodifiableMap.containsValue(personsArray[pregeneratedLookupIndexes[i]]));
        }
    }

    @Benchmark
    @OperationsPerInvocation(1)
    public void mapContainsValueSequentialAccess(Blackhole blackhole) {
        for (int i = 0; i < mapSize; i++) {
            blackhole.consume(unmodifiableMap.containsValue(personsArray[i]));
        }
    }
}
