package S3112824.commons.unmodifiablemap.decoratorDefault.decorated_layers;

import S3112824.jsonGeneration.model.Person;
import S3112824.parents.Primitive_Primitive_Pregen_Modulus_BaseMapClass;
import org.apache.commons.collections4.map.LinkedMap;
import org.apache.commons.collections4.map.alternativepattern.UnmodifiableOrderedMapDecoratorLayer3;
import org.openjdk.jmh.annotations.Setup;

import java.io.IOException;

public class Pregen_Modulus_Primitive_Decorator_Layer3 extends Primitive_Primitive_Pregen_Modulus_BaseMapClass {

    protected UnmodifiableOrderedMapDecoratorLayer3<Integer, Person> unmodifiableMap;
    @Setup
    @Override
    public void setup() throws IOException {
        super.setup();
        unmodifiableMap = (UnmodifiableOrderedMapDecoratorLayer3<Integer, Person>) UnmodifiableOrderedMapDecoratorLayer3.unmodifiableOrderedMapNoDecorator(new LinkedMap<>(personsMap));
    }
}
