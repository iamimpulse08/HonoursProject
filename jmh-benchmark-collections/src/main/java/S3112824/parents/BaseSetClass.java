package S3112824.parents;

import S3112824.jsonGeneration.model.Person;

import java.io.IOException;
import java.util.*;

public class BaseSetClass extends JMHBenchmark {

    /**
     * This is a HashSet by default.
     */
    protected Set<Person> personsSet;

    /**
     * Extends original behaviour by setting the personsSet variable.
     * @throws IOException
     */
    @Override
    public void setup() throws IOException {
        super.setup();
    }

    public Set<Person> generatePersonsHashSet() {
        return new HashSet<>(Arrays.stream(personsArray).toList());
    }

    public Set<Person> generatePersonsTreeSet() {
        return new TreeSet<>(Arrays.stream(personsArray).toList());
    }

    public Set<Person> generatePersonsLinkedHashSet() {
        return new LinkedHashSet<>(Arrays.stream(personsArray).toList());
    }

    public Set<Person> generateEmptyHashSet() {
        return new HashSet<>();
    }
}
