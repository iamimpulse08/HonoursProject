package S3112824.commons.unmodifiablemap.decoratorDefault.decorated_layers;

import S3112824.jsonGeneration.model.Person;
import S3112824.parents.Primitive_Primitive_Pregen_Modulus_BaseMapClass;
import org.apache.commons.collections4.map.LinkedMap;
import org.apache.commons.collections4.map.alternativepattern.UnmodifiableOrderedMapDecorator;
import org.openjdk.jmh.annotations.Setup;

import java.io.IOException;


/**
 * This class, and similarly its variations, layer 1 -> 4 test artificial decorator with the implemented changes where I removed the decorator pattern from apache commons
 *
 * This explicitly isolates all bucketing / caching operation differences and looks at the difference at each link in the chain.
 *
 *
 * We test the decorator on its own, then slowly add layer by layer, such that each layer adds ".super()." to the underlying method calls.
 *
 *
 * Note that the method called "NoDecorator" is wrong, I just cba to rename and recompile, it takes time I dont want to spend.
 */
public class Pregen_Modulus_Primitive_Decorator_Layer1 extends Primitive_Primitive_Pregen_Modulus_BaseMapClass {

    protected UnmodifiableOrderedMapDecorator<Integer, Person> unmodifiableMap;
    @Setup
    @Override
    public void setup() throws IOException {
        super.setup();
        unmodifiableMap = (UnmodifiableOrderedMapDecorator<Integer, Person>) UnmodifiableOrderedMapDecorator.unmodifiableOrderedMapNoDecorator(new LinkedMap<>(personsMap));
    }
}
