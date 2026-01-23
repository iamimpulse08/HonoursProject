package S3112824.parents;

import S3112824.jsonGeneration.model.Person;

import java.io.IOException;
import java.util.List;

public class BaseListClass extends JMHBenchmark {
    protected List<Person> personsList;

    @Override
    public void setup() throws IOException {
        super.setup();
        this.personsList = getPersonsList();
    }


}
