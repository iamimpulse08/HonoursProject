package S3112824.commons.unmodifiablemap.decoratorDefault.alternativedesign;

import S3112824.jsonGeneration.model.Person;
import S3112824.parents.Primitive_Primitive_Pregen_Modulus_BaseMapClass;
import org.apache.commons.collections4.map.LinkedMap;
import org.apache.commons.collections4.map.alternativepattern.UnmodifiableOrderedMapDecorator;
import org.apache.commons.collections4.map.alternativepattern.UnmodifiableOrderedMap_DirectAccess_NoSuperClass;
import org.apache.commons.collections4.map.alternativepattern.UnmodifiableOrderedMap_DirectAccess_NoSuperClass_ConcreteTyped;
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
public class Apache_Pregen_Mod_Prim_Decorator_DirectFieldAccess_NoSuperClass_Concrete extends Primitive_Primitive_Pregen_Modulus_BaseMapClass {

    protected UnmodifiableOrderedMap_DirectAccess_NoSuperClass_ConcreteTyped<Integer, Person> unmodifiableMap;
    @Setup
    @Override
    public void setup() throws IOException {
        super.setup();
        unmodifiableMap = (UnmodifiableOrderedMap_DirectAccess_NoSuperClass_ConcreteTyped<Integer, Person>) UnmodifiableOrderedMap_DirectAccess_NoSuperClass_ConcreteTyped.unmodifiableOrderedMap(new LinkedMap<>(personsMap));
    }
}
