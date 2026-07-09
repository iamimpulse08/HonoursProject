package S3112824.parents;

import S3112824.jsonGeneration.model.Person;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.openjdk.jmh.annotations.*;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@State(Scope.Benchmark)
@BenchmarkMode(Mode.SingleShotTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
public class Pregen_Modulus_JMHBenchmark {

    protected Person[] personsArray;
    protected Integer[] pregeneratedLookupIndexes;
    protected Integer[] pregeneratedModulusLookupIndexes;

    Random random = new Random(45);

    @Setup
    public void setup() throws IOException {
        this.personsArray = generatePersonsArray();
        this.pregeneratedLookupIndexes = getPregeneratedLookupIndexes();
        this.pregeneratedModulusLookupIndexes = pregeneratedModulusLookupIndexes();
    }


    public Person[] generatePersonsArray() throws IOException {
        return getPersonsList().toArray(new Person[0]);
    }

    public List<Person> getPersonsList() throws IOException {
        ObjectMapper mapper = new ObjectMapper();



        StringBuilder jsonSelfGeneratedPersonsData = new StringBuilder("shared-data/json/");

        jsonSelfGeneratedPersonsData.append(this.datasetSize);
        jsonSelfGeneratedPersonsData.append("-output.json")  ;

        File jsonDataset = new File(jsonSelfGeneratedPersonsData.toString());


        return mapper.readValue(jsonDataset,
                mapper.getTypeFactory().constructCollectionType(List.class, Person.class));
    }

    public Integer[] pregeneratedModulusLookupIndexes() {
        Integer[] pregeneratedModulusLookupIndexes;

        pregeneratedModulusLookupIndexes = new Integer[operationsPerInvocation];

        for (int i = 0; i < operationsPerInvocation; i++) {
            pregeneratedModulusLookupIndexes[i] = i % personsArray.length;
        }

        return pregeneratedModulusLookupIndexes;
    }

    public Integer[] getPregeneratedLookupIndexes() {
        Integer[] pregeneratedLookupIndexes;

        // create an array of X number of indexes filled with data of testData.size()-2.
        pregeneratedLookupIndexes = new Integer[operationsPerInvocation];

        for (int i = 0; i < operationsPerInvocation; i++) {
            pregeneratedLookupIndexes[i] = random.nextInt(personsArray.length);
        }
        return pregeneratedLookupIndexes;
    }

    public int getDatasetSize() {
        return datasetSize;
    }

    public final int getOperationsPerInvocation() {
        return operationsPerInvocation;
    }

    // 1 mil produces heap space OOM bucket overflow immediately obvious.
    // 100k appears to draw 70% overall utilisation, but closer to 100% on the first 4 cores <- this test is extremely long EST: 5:45, but has been well over.
    // 10k appears manageable but still takes a large amount of time
    @Param({"50000"})
    public static int datasetSize;
    public static final int operationsPerInvocation = 100_000_000; // 100k // 20_000_000; // 2 billion hits java heap space maximum lmfao.


}
