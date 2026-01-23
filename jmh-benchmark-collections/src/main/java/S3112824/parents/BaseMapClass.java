package S3112824.parents;

import S3112824.jsonGeneration.model.Person;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BaseMapClass extends JMHBenchmark {

    protected Map<Integer, Person> personsMap;

    @Override
    public void setup() throws IOException {
        super.setup();


    }

    /**
     * Setup option
     * @param list
     * @return
     */
    public Map<Integer, Person> generatePersonsHashMap(List<Person> list) {

        this.personsMap = new HashMap<>();
    }
}
