package S3112824.commons.unmodifiablemap.decoratorRemoved;

import S3112824.jsonGeneration.model.Person;
import S3112824.parents.BaseMapClass;
import org.apache.commons.collections4.OrderedMap;
import org.apache.commons.collections4.map.LinkedMap;
import org.apache.commons.collections4.map.UnmodifiableOrderedMap;
import org.apache.commons.collections4.map.alternativepattern.UnmodifiableOrderedMapNoDecorator;
import org.openjdk.jmh.annotations.Setup;

import java.io.IOException;
import java.util.Map;

public class UnmodifiableOrderedMapBenchmark extends BaseMapClass {

    protected UnmodifiableOrderedMapNoDecorator<Integer, Person> unmodifiableMap;
    @Setup
    @Override
    public void setup() throws IOException {
        super.setup();
        //OrderedMap<Integer, Person> orderedMap = new LinkedMap<>(personsMap);
        unmodifiableMap = (UnmodifiableOrderedMapNoDecorator<Integer, Person>) UnmodifiableOrderedMapNoDecorator.unmodifiableOrderedMapNoDecorator((new LinkedMap<>(personsMap)));
    }
}
