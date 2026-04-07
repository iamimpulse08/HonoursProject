package S3112824.commons.unmodifiablemap.decoratorDefault.decorated_layers;

import S3112824.jsonGeneration.model.Person;
import S3112824.parents.Primitive_Primitive_Pregen_Modulus_BaseMapClass;
import org.apache.commons.collections4.map.LinkedMap;
import org.apache.commons.collections4.map.alternativepattern.UnmodifiableOrderedMapDecoratorLayer2;
import org.openjdk.jmh.annotations.Setup;

import java.io.IOException;

public class Pregen_Modulus_Primitive_Decorator_Layer2 extends Primitive_Primitive_Pregen_Modulus_BaseMapClass {

    protected UnmodifiableOrderedMapDecoratorLayer2<Integer, Person> unmodifiableMap;
    @Setup
    @Override
    public void setup() throws IOException {
        super.setup();
        unmodifiableMap = (UnmodifiableOrderedMapDecoratorLayer2<Integer, Person>) UnmodifiableOrderedMapDecoratorLayer2.unmodifiableOrderedMapNoDecorator(new LinkedMap<>(personsMap));
    }
}
