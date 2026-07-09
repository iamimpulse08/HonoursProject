package S3112824.parents;

import S3112824.jsonGeneration.model.Person;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * It is up to the object which is extending this class to generate the map for the benchmark.
 */
public class Primitive_Primitive_Pregen_Modulus_BaseMapClass extends Primitive_Pregen_Modulus_JMHBenchmark {

    protected Map<Integer, Person> personsMap;
    //protected Map<Integer, Person> datasetMap;

    @Override
    public void setup() throws IOException {
        super.setup();

        this.personsMap = generatePersonsHashMap();
    }

    public Map<Integer, Person> generatePersonsHashMap() {
        HashMap<Integer, Person> personsHashMap = new HashMap<>();

        for (int i = 0; i < datasetSize; i++) {
            personsHashMap.put(i, personsArray[i]);
        }

        return personsHashMap;
    }
}
