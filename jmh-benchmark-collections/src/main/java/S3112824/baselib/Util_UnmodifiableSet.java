package S3112824.baselib;

import S3112824.parents.BaseSetClass;
import S3112824.parents.interfaces.HashSubType;
import S3112824.jsonGeneration.model.Person;
import org.openjdk.jmh.infra.Blackhole;

import java.util.Collections;
import java.util.Set;

public class Util_UnmodifiableSet extends BaseSetClass implements HashSubType {

    protected Set<Person> unmodifiableSet;

    public void setup() {
        unmodifiableSet = Collections.unmodifiableSet(personsSet);
    }

    /**
     * This test iterates through all elements of pregenerated lookup indexes to get a random item from "personsList"
     * @param blackhole
     */
    public void containsRandomAccess(Blackhole blackhole) {
        for (int i = 0; i < datasetSize; i++) {
            blackhole.consume(unmodifiableSet.contains(personsArray[pregeneratedLookupIndexes[i]]));
        }
    }

    /**
     * This test iterates through all elements of the persons array in-order.
     * @param blackhole
     */
    public void containsFor0toN(Blackhole blackhole) {
        for (int i = 0; i < datasetSize; i++) {
            blackhole.consume(unmodifiableSet.contains(personsArray[i]));
        }
    }
}
