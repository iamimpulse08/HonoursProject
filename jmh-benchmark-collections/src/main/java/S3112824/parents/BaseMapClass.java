package S3112824.parents;

import S3112824.jsonGeneration.model.Person;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BaseMapClass extends JMHBenchmark {

    protected Map<Integer, Person> personsMap;

    @Override
    public void setup() throws IOException {
        super.setup();
        this.personsMap = generatePersonsHashMap();
    }

    public Map<Integer, Person> generatePersonsHashMap() {
        HashMap<Integer, Person> personsHashMap = new HashMap<>();

        for (int i = 0; i < mapSize; i++) {
            personsHashMap.put(i, personsArray[i]);
        }

        return personsHashMap;
    }
}
