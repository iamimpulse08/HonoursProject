package S3112824.commons.unmodifiablemap.decoratorDefault;

import S3112824.jsonGeneration.model.Person;
import S3112824.parents.Primitive_BaseMapClass;
import S3112824.parents.Primitive_JMHBenchmark;
import S3112824.parents.Primitive_Primitive_Pregen_Modulus_BaseMapClass;
import org.apache.commons.collections4.map.LinkedMap;
import org.apache.commons.collections4.map.UnmodifiableOrderedMap;
import org.openjdk.jmh.annotations.Setup;

import java.io.IOException;

public class Pregen_Primitive_DecoratedUnmodifiableOrderedMap extends Primitive_BaseMapClass {

    protected UnmodifiableOrderedMap<Integer, Person> unmodifiableMap;
    @Setup
    @Override
    public void setup() throws IOException {
        super.setup();
        unmodifiableMap = (UnmodifiableOrderedMap<Integer, Person>) UnmodifiableOrderedMap.unmodifiableOrderedMap(new LinkedMap<>(personsMap));
    }
}
