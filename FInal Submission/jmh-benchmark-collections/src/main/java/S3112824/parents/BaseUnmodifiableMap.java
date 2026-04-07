/*package S3112824.parents;

import S3112824.parents.interfaces.HeavyWeightLinkedMapOperations;
import S3112824.parents.interfaces.LightWeightLinkedMapOperations;
import S3112824.parents.interfaces.MapOperations;
import S3112824.jsonGeneration.model.Person;
import org.apache.commons.collections4.map.UnmodifiableMap;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.OperationsPerInvocation;
import org.openjdk.jmh.infra.Blackhole;

import java.util.Map;

public class BaseUnmodifiableMap extends BaseMapClass implements MapOperations, LightWeightLinkedMapOperations, HeavyWeightLinkedMapOperations {

    Map<Integer, Person> unmodifiableMap = UnmodifiableMap.unmodifiableMap(null);

    @Benchmark
    @OperationsPerInvocation(operationsPerInvocation)
    @Override
    public void previousKeySequentialAccess(Blackhole blackhole) {
        for (int i = 0; i < operationsPerInvocation; i++) {
            blackhole.consume(unmodifiableMap.previousKey(i % datasetSize));
        }
    }

    @Override
    public void nextKeySequentialAccess(Blackhole blackhole) {

    }

    @Override
    public void firstKeySequentialAccess(Blackhole blackhole) {

    }

    @Override
    public void lastKeySequentialAccess(Blackhole blackhole) {

    }

    @Override
    public void getRandomAccess(Blackhole blackhole) {

    }

    @Override
    public void getSequentialAccess(Blackhole blackhole) {

    }

    @Override
    public void entrySet(Blackhole blackhole) {

    }

    @Override
    public void keySet(Blackhole blackhole) {

    }

    @Override
    public void values(Blackhole blackhole) {

    }

    @Override
    public void containsKeySequentialAccess(Blackhole blackhole) {

    }

    @Override
    public void containsKeyRandomAccess(Blackhole blackhole) {

    }
}*/
