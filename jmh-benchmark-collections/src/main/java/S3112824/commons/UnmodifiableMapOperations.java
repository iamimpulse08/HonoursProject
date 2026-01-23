package S3112824.commons;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.infra.Blackhole;

import java.util.Set;

public class UnmodifiableMapOperations extends UnmodifiableMapBenchmark {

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
    public void mapRandomAccess(Blackhole blackhole) {
        for (int i = 0; i < mapSize; i++) {
            blackhole.consume(unmodifiableMap.get(pregeneratedLookupIndexes[i]));
        }
    }

    @Benchmark
    public void mapSequentialAccess(Blackhole blackhole) {
        for (int i = 0; i < mapSize; i++) {
            blackhole.consume(unmodifiableMap.get(i));
        }
    }

    @Benchmark
    public void mapContainsKeyRandomAccess(Blackhole blackhole) {
        for (int i = 0; i < mapSize; i++) {
            blackhole.consume(unmodifiableMap.containsKey(pregeneratedLookupIndexes[i]));
        }
    }

    @Benchmark
    public void mapContainsKeySequentialAccess(Blackhole blackhole) {
        for (int i = 0; i < mapSize; i++) {
            blackhole.consume(unmodifiableMap.containsKey(i));
        }
    }

    @Benchmark
    public void mapContainsValueRandomAccess(Blackhole blackhole) {
        for (int i = 0; i < mapSize; i++) {
            blackhole.consume(unmodifiableMap.containsValue(personsArray[pregeneratedLookupIndexes[i]]));
        }
    }

    @Benchmark
    public void mapContainsValueSequentialAccess(Blackhole blackhole) {
        for (int i = 0; i < mapSize; i++) {
            blackhole.consume(unmodifiableMap.containsValue(personsArray[i]));
        }
    }


}
