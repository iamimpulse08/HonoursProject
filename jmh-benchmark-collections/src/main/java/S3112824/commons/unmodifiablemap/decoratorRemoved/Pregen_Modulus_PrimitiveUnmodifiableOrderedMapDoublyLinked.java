package S3112824.commons.unmodifiablemap.decoratorRemoved;

import S3112824.jsonGeneration.model.Person;
import S3112824.parents.Primitive_BaseMapClass;
import S3112824.parents.Primitive_Primitive_Pregen_Modulus_BaseMapClass;
import org.apache.commons.collections4.map.LinkedMap;
import org.apache.commons.collections4.map.alternativepattern.UnmodifiableOrderedMapNoDecoratorWithDoublyLinkedMap;
import org.openjdk.jmh.annotations.Setup;

import java.io.IOException;

public class Pregen_Modulus_PrimitiveUnmodifiableOrderedMapDoublyLinked extends Primitive_Primitive_Pregen_Modulus_BaseMapClass {

    protected UnmodifiableOrderedMapNoDecoratorWithDoublyLinkedMap<Integer, Person> unmodifiableMap;
    @Setup
    @Override
    public void setup() throws IOException {
        super.setup();
        //OrderedMap<Integer, Person> orderedMap = new LinkedMap<>(personsMap);
        unmodifiableMap = (UnmodifiableOrderedMapNoDecoratorWithDoublyLinkedMap<Integer, Person>) UnmodifiableOrderedMapNoDecoratorWithDoublyLinkedMap.unmodifiableOrderedMapNoDecorator((new LinkedMap<>(personsMap)));
    }
}
