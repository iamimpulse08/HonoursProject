package S3112824.commons.unmodifiablemap.decoratorDefault;

import S3112824.jsonGeneration.model.Person;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.OperationsPerInvocation;
import org.openjdk.jmh.infra.Blackhole;

import java.io.IOException;
import java.util.Map;

public class Commons_Decorated extends DecoratedUnmodifiableOrderedMapBenchmark {

    @Override
    public void setup() throws IOException {
        super.setup();
    }

    @Benchmark
    @OperationsPerInvocation(Operations)
    public void decoratedGetRandomAccess(Blackhole blackhole) {
        for (int i = 0; i < mapSize; i++) {
            blackhole.consume(unmodifiableMap.get(pregeneratedLookupIndexes[i]));
        }
    }

    @Benchmark
    @OperationsPerInvocation(Operations)
    public void decoratedGetSequentialAccess(Blackhole blackhole) {
        for (int i = 0; i < mapSize; i++) {
            blackhole.consume(unmodifiableMap.get(i));
        }
    }

    @Benchmark
    @OperationsPerInvocation(100)
    public void decoratedEntrySetIterator(Blackhole blackhole) {
        for (int i = 0; i < 100; i++) { // fixed 100 for testing, iterates over 100k elements 100 times..
            for (Map.Entry<Integer, Person> integerPersonEntry : unmodifiableMap.entrySet()) {
                blackhole.consume(integerPersonEntry);
            }
        }
    }

    @Benchmark
    @OperationsPerInvocation(Operations)
    public void decoratedKeySetIterator(Blackhole blackhole) {
        for (Integer integer : unmodifiableMap.keySet()) {
            blackhole.consume(integer);
        }
    }

    @Benchmark
    @OperationsPerInvocation(Operations)
    public void decoratedValuesIterator(Blackhole blackhole) {
        for (Person person : unmodifiableMap.values()) {
            blackhole.consume(person);
        }
    }

    @Benchmark
    @OperationsPerInvocation(Operations)
    public void decoratedNextKeyRandomAccess(Blackhole blackhole) {
        for (int i = 0; i < mapSize; i++) {
            blackhole.consume(unmodifiableMap.nextKey(pregeneratedLookupIndexes[i]));
        }
    }

    // TODO IMPLEMENT THE BELOW OPERATION WITHIN COMMONS
/*    @Benchmark
    public void decoratedPreviousKeyRandomAccess(Blackhole blackhole) {
        for (int i = 0; i < mapSize; i++) {
            blackhole.consume(unmodifiableMap.previousKey(pregeneratedLookupIndexes[i]));
        }
    }*/


    @Benchmark
    @OperationsPerInvocation(Operations)
    public void decoratedContainsKeySequentialAccess(Blackhole blackhole) {
        for (int i = 0; i < mapSize; i++) {
            blackhole.consume(unmodifiableMap.containsKey(i));
        }
    }

    @Benchmark
    @OperationsPerInvocation(Operations)
    public void decoratedContainsKeyRandomAccess(Blackhole blackhole) {
        for (int i = 0; i < mapSize; i++) {
            blackhole.consume(unmodifiableMap.containsKey(pregeneratedLookupIndexes[i]));
        }
    }
}
