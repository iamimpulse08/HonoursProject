package S3112824.commons;

import S3112824.jsonGeneration.model.Person;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.infra.Blackhole;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

public class UnmodifiableMapOperations extends UnmodifiableMapBenchmark {

    @Benchmark
    public void unmodifiableMapGet(Blackhole blackhole) {
        for (int i = 0; i < mapSize; i++) {
            blackhole.consume(unmodifiableMap.get(pregeneratedLookupIndexes[i]));
        }

    }

    /**
     * Used in "for each" operations going over maps of customers to ID's, for example (?)
     */
    @Benchmark
    public void unmodifiableMapEntrySet(Blackhole blackhole) {
       Set<Map.Entry<Integer, Person>> entrySet = unmodifiableMap.entrySet();
       blackhole.consume(entrySet);
    }

    @Benchmark
    public void unmodifiableMapValues(Blackhole blackhole) {
        Collection<Person> values = unmodifiableMap.values();
        blackhole.consume(values);
    }

    @Benchmark
    public void unmodifiableMapKeySet(Blackhole blackhole) {
        Set<Integer> keySet = unmodifiableMap.keySet();
        blackhole.consume(keySet);
    }


}
