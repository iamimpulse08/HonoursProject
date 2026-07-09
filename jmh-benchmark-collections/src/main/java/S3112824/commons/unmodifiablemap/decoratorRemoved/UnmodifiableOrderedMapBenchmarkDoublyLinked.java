package S3112824.commons.unmodifiablemap.decoratorRemoved;

import S3112824.jsonGeneration.model.Person;
import S3112824.parents.BaseMapClass;
import org.apache.commons.collections4.map.LinkedMap;
import org.apache.commons.collections4.map.alternativepattern.UnmodifiableOrderedMapNoDecorator;
import org.apache.commons.collections4.map.alternativepattern.UnmodifiableOrderedMapNoDecoratorWithDoublyLinkedMap;
import org.openjdk.jmh.annotations.Setup;

import java.io.IOException;

public class UnmodifiableOrderedMapBenchmarkDoublyLinked extends BaseMapClass {

    protected UnmodifiableOrderedMapNoDecoratorWithDoublyLinkedMap<Integer, Person> unmodifiableMap;
    @Setup
    @Override
    public void setup() throws IOException {
        super.setup();
        //OrderedMap<Integer, Person> orderedMap = new LinkedMap<>(personsMap);
        unmodifiableMap = (UnmodifiableOrderedMapNoDecoratorWithDoublyLinkedMap<Integer, Person>) UnmodifiableOrderedMapNoDecoratorWithDoublyLinkedMap.unmodifiableOrderedMapNoDecorator((new LinkedMap<>(personsMap)));
    }
}
