package S3112824.guava;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableListMultimap;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;


import S3112824.jsonGeneration.model.Role;
import S3112824.jsonGeneration.model.Person;
import S3112824.jsonGeneration.RandomModelDataGenerator;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@State(Scope.Benchmark)
@BenchmarkMode(Mode.All)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
public class GuavaCollections {

    private List<Person> personsList;
    private Map<Integer, Person> personsMap;
    RandomModelDataGenerator generator;

    private final String repositoryRoot = "C:\\Users\\kiera\\Documents\\CSCU9Z7 Honours Project\\BenchmarkingSuite";
    private final String jsonSelfGeneratedPersonsData = repositoryRoot + "\\shared-data\\json\\output.json";
    private int[] pregeneratedLookupIndexes;


    @Setup
    public void setup() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        Random random = new Random(40);
        generator = new RandomModelDataGenerator();

        File jsonDataset = new File(jsonSelfGeneratedPersonsData);
        personsList = mapper.readValue(jsonDataset,
                mapper.getTypeFactory().constructCollectionType(List.class, Person.class));


        // create an array of X number of indexes filled with data of testData.size()-2.
        pregeneratedLookupIndexes = new int[mapSize];

        for (int i = 0; i < pregeneratedLookupIndexes.length-1; i++) {
            pregeneratedLookupIndexes[i] = random.nextInt(personsList.size());
        }

        personsMap = generateMapCollection();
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

    /**
     * Setup option
     * @param list
     * @return
     */
    public Map<Integer, Person> generateMapOfPersonsData(List<Person> list) {

        Map<Integer, Person> map = new HashMap<>(list.size());

        for (int i = 0; i < list.size(); i++) {
            map.put(i, list.get(i));
        }
        return map;
    }



    // 1 mil produces heap space OOM bucket overflow immediately obvious.
    // 100k appears to draw 70% overall utilisation, but closer to 100% on the first 4 cores <- this test is extremely long EST: 5:45, but has been well over.
    // 10k appears manageable but still takes a large amount of time
    @Param({"10000"})
    private int mapSize;

    //@Benchmark
    public ImmutableSet<Person> ImmutableSetBuilder() {
        ImmutableSet.Builder<Person> builder = ImmutableSet.builder();
        
        for (int i = 0; i < mapSize; i++) {
            // convert the ImmutableSet to a List and get a random element from it (JIT can't hoist this)
            Person person = personsList.get(pregeneratedLookupIndexes[i]);
            builder.add(person);
        }

        return builder.build();
    }

    //@Benchmark
    public void ImmutableMapBuilderPersonID(Blackhole blackhole) {
        ImmutableList.Builder<Person> immutableListBuilder = ImmutableList.builder();
        ImmutableListMultimap.Builder<String, ImmutableList<Person>> personImmutableMultiMapBuilder = ImmutableListMultimap.builder();
        ImmutableMap.Builder<String, ImmutableList<Person>> personImmutableMapBuilder = ImmutableMap.builder();

        // add every entry to the list, then reduce it down to non-duplicates only.
        for (int i = 0; i < mapSize; i++) {
            Person person = personsList.get(pregeneratedLookupIndexes[i]);
            immutableListBuilder.add(person);
        }
        // every person added by this point, so we can build the finalised List, can contain duplicates.
        ImmutableList<Person> personImmutableList = immutableListBuilder.build();

        for (Person person : personImmutableList) {
            // reinitialise the object each iteration to see how it handles.
            personImmutableMapBuilder = ImmutableMap.builder();


            personImmutableMapBuilder.put(person.getId().toString(), personImmutableList);
            ImmutableMap<String, ImmutableList<Person>> a = personImmutableMapBuilder.build();

            //personImmutableMultiMapBuilder.put(person.getId().toString(), a);
        }
        /* TODO Ignore the fact this code doesn't work, how does the idea of modifying ImmutableMap . build() to keep the same Immutable map (effectively making it fit for repurpose).
            Instead of building a new ImmutableMap Builder every single time, we just reuse the same one, check the energy consumption different

            Full Method Below:
            private ImmutableMap<K, V> build(boolean throwIfDuplicateKeys) {
            switch (this.size) {
                case 0:
                    return ImmutableMap.<K, V>of();
                case 1:
                    Map.Entry<K, V> onlyEntry = (Map.Entry)Objects.requireNonNull(this.entries[0]);
                    return ImmutableMap.<K, V>of(onlyEntry.getKey(), onlyEntry.getValue());
                default:
                    int localSize = this.size;
                    Map.Entry<K, V>[] localEntries;
                    if (this.valueComparator == null) {
                        localEntries = this.entries;
                    } else {
                        if (this.entriesUsed) {
                            this.entries = (Map.Entry[])Arrays.copyOf(this.entries, this.size);
                        }

                        Map.Entry<K, V>[] nonNullEntries = this.entries;
                        if (!throwIfDuplicateKeys) {
                            Map.Entry<K, V>[] lastEntryForEachKey = lastEntryForEachKey(nonNullEntries, this.size);
                            if (lastEntryForEachKey != null) {
                                nonNullEntries = lastEntryForEachKey;
                                localSize = lastEntryForEachKey.length;
                            }
                        }

                        Arrays.sort(nonNullEntries, 0, localSize, Ordering.from(this.valueComparator).onResultOf(Map.Entry::getValue));
                        localEntries = nonNullEntries;
                    } // TODO Somewhere near here, set all variables of "this" to initialised values;
                          could also see the performance impact of just creating shit loads of Builders before and after to see the difference.

                    this.entriesUsed = true;
                    return RegularImmutableMap.fromEntryArray(localSize, localEntries, throwIfDuplicateKeys);
            }
        }
        * */



        for (Person person : personImmutableList) {
            personImmutableMultiMapBuilder.put(person.getId().toString(), personImmutableList) ;
        }

        blackhole.consume(personImmutableMultiMapBuilder);
    }

    /**
     * This benchmark tests the energy efficiency of recreating the Builder object every time.
     */
    //@Benchmark // RUNNABLE BENCHMARK AS OF 5/1/2026.
    public void ImmutableMapBuilderNewObjectEveryTime(Blackhole blackhole) {
        // this builder is constructed, data is put into it. It is then re-built at every iteration point of the loop,
        for (int i = 0; i < mapSize; i++) {
            ImmutableMap.Builder<Integer, Person> personImmutableMapBuilder = ImmutableMap.builder();

            for (int j = 0; j < mapSize; j++) {
                Person person = personsList.get(pregeneratedLookupIndexes[i]);
                personImmutableMapBuilder.put(j, person);
            }

            // build and consume
            ImmutableMap<Integer, Person> map = personImmutableMapBuilder.build();
            blackhole.consume(map);
        }
    }

    /**
     * This benchmark tests the efficiency of using the static copyOf method.
     * In theory,
     * by changing the background code of this could reduce garbage collection and additional object allocation.
     *
     * Result:
     */
    @Benchmark // RUNNABLE BENCHMARK AS OF 5/1/2026.
    public void ImmutableMapCopyOf(Blackhole blackhole) {
        ImmutableMap<Integer, Person> toCopy = ImmutableMap.copyOf(personsMap);
        blackhole.consume(toCopy);
    }

    public void doNothing() throws InterruptedException {
        Thread.sleep(10000);
    }






    /**
     * This benchmark tests the energy efficiency of reusing the same Builder object every time.
     * @param blackhole A blackhole to remove dead code elimination of the finalised ImmutableList.Builder()
     */
    //@Benchmark
    public void ImmutableMapBuilderSameObject(Blackhole blackhole) {
        // this builder is constructed, data is put into it, it is then re-built at every iteration point of the loop,
        // while keeping record of the map within the List.
        // TODO This needs to be an implementation which discards duplicate entries (?) or handles it appropriately.
        ImmutableMap.Builder<Integer, Person> personImmutableMapBuilder  = ImmutableMap.builder();;

        // reinitialise the object each iteration to see how it handles the behaviour
        for (int i = 0; i < mapSize; i++) {
            // select a random person out of the test data.
            Person person = personsList.get(pregeneratedLookupIndexes[i]);

            // put the data into the map to test how it handles that operation.
            personImmutableMapBuilder.put(i, person);

            // finally, add the map to the list; after this point the object is ready to be "re-used".
            blackhole.consume(personImmutableMapBuilder.build());

            // TODO ImmutableMapBuilder should contain no objects, should be of size 0.

        }
        // each "cycle" of this test runs for ~350 - 1k ms at 1 million mapSize.
    }

    // TODO Full error stack trace (only affects bottom because it doesn't re-use itself every time.:
    /*
    java.lang.IllegalArgumentException: Multiple entries with same key: b873fcd0-8c3e-42d3-823e-d150ca392175=Person{name='mpufyzmmkxqyesxwjohw', age=2081, email='hrlbowcevmdagkqenhll@gmail.com', role=Role{title='oiuqgecbry', duties='esaannsius', salary=3486528.000000}} and b873fcd0-8c3e-42d3-823e-d150ca392175=Person{name='mpufyzmmkxqyesxwjohw', age=2081, email='hrlbowcevmdagkqenhll@gmail.com', role=Role{title='oiuqgecbry', duties='esaannsius', salary=3486528.000000}}
	at com.google.common.collect.ImmutableMap.conflictException(ImmutableMap.java:382)
	at com.google.common.collect.ImmutableMap.checkNoConflict(ImmutableMap.java:376)
	at com.google.common.collect.RegularImmutableMap.checkNoConflictInKeyBucket(RegularImmutableMap.java:245)
	at com.google.common.collect.RegularImmutableMap.fromEntryArrayCheckingBucketOverflow(RegularImmutableMap.java:134)
	at com.google.common.collect.RegularImmutableMap.fromEntryArray(RegularImmutableMap.java:96)
	at com.google.common.collect.ImmutableMap$Builder.build(ImmutableMap.java:579)
	at com.google.common.collect.ImmutableMap$Builder.buildOrThrow(ImmutableMap.java:607)
	at com.google.common.collect.ImmutableMap$Builder.build(ImmutableMap.java:594)
     */
}
