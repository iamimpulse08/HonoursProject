package S3112824.commons.unmodifiablemap.testing;

import S3112824.commons.unmodifiablemap.decoratorDefault.DecoratedUnmodifiableOrderedMapBenchmark;
import S3112824.jsonGeneration.model.Person;
import org.apache.commons.collections4.OrderedMap;
import org.apache.commons.collections4.map.LinkedMap;
import org.apache.commons.collections4.map.UnmodifiableOrderedMap;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.OperationsPerInvocation;

import java.io.IOException;

public class availableUnmodifiableSortedMapOperations extends DecoratedUnmodifiableOrderedMapBenchmark {

    @Override
    public void setup() throws IOException {
        super.setup();
    }

    @Benchmark
    @OperationsPerInvocation(1)
    public void test() {
        OrderedMap<Integer, Person> orderedMap = new LinkedMap<>(personsMap);
        OrderedMap<Integer, Person> unmodifiableOrderedMap = UnmodifiableOrderedMap.unmodifiableOrderedMap(orderedMap);
    }
}
