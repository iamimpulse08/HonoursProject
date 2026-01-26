package S3112824.commons.unmodifiablemap.decoratorDefault;

import S3112824.parents.BaseMapClass;
import S3112824.jsonGeneration.model.Person;
import org.apache.commons.collections4.OrderedMap;
import org.apache.commons.collections4.map.LinkedMap;
import org.apache.commons.collections4.map.UnmodifiableOrderedMap;
import org.openjdk.jmh.annotations.Setup;

import java.io.IOException;

public class BaseUnmodifiableOrderedMapBenchmark extends BaseMapClass {

    protected org.apache.commons.collections4.map.UnmodifiableOrderedMap<Integer, Person> unmodifiableMap;
    @Setup
    @Override
    public void setup() throws IOException {
        super.setup();
        OrderedMap<Integer, Person> orderedMap = new LinkedMap<>(personsMap);
        unmodifiableMap = (UnmodifiableOrderedMap<Integer, Person>) UnmodifiableOrderedMap.unmodifiableOrderedMap(orderedMap);
    }
}
