package S3112824.parents;


import S3112824.jsonGeneration.RandomModelDataGenerator;
import S3112824.jsonGeneration.model.Person;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.openjdk.jmh.annotations.*;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;

@State(Scope.Benchmark)
@BenchmarkMode(Mode.All)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
public class JMHBenchmark {

    protected Person[] personsArray;

    private final String jsonSelfGeneratedPersonsData = "shared-data\\json\\output.json";
    protected int[] pregeneratedLookupIndexes;

    RandomModelDataGenerator generator;
    Random random = new Random(40);

    @Setup
    public void setup() throws IOException {
        generator = new RandomModelDataGenerator();

        this.pregeneratedLookupIndexes = getPregeneratedLookupIndexes();
    }



    public List<Person> getPersonsList() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        File jsonDataset = new File(jsonSelfGeneratedPersonsData);


        return mapper.readValue(jsonDataset,
                mapper.getTypeFactory().constructCollectionType(List.class, Person.class));
    }

    public Map<Integer, Person> getPersonsMap() throws IOException {
        return generateMapCollection();
    }

    public int[] getPregeneratedLookupIndexes() {
        int[] pregeneratedLookupIndexes;

        // create an array of X number of indexes filled with data of testData.size()-2.
        pregeneratedLookupIndexes = new int[mapSize];

        for (int i = 0; i < pregeneratedLookupIndexes.length-1; i++) {
            pregeneratedLookupIndexes[i] = random.nextInt(personsArray.length);
        }
        return pregeneratedLookupIndexes;
    }

    /**
     * Generates a List to use for the test to use from RandomModelDataGenerator.s
     * @return A list of random Person objects.
     */
    private List<Person> generateCollection() {
        return generator.generatePersons(mapSize);
    }

    private Map<Integer, Person> generateMapCollection() {
        return generateMapOfPersonsData(generateCollection());
    }





    // 1 mil produces heap space OOM bucket overflow immediately obvious.
    // 100k appears to draw 70% overall utilisation, but closer to 100% on the first 4 cores <- this test is extremely long EST: 5:45, but has been well over.
    // 10k appears manageable but still takes a large amount of time
    @Param({"10000"})
    protected int mapSize;
}
