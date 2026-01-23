package S3112824.commons;

import S3112824.parents.BaseMapClass;
import S3112824.parents.JMHBenchmark;
import S3112824.jsonGeneration.model.Person;
import org.openjdk.jmh.annotations.Setup;

import java.io.IOException;

public class UnmodifiableMapBenchmark extends BaseMapClass {

    org.apache.commons.collections4.map.UnmodifiableMap<Integer, Person> unmodifiableMap;
    @Setup
    @Override
    public void setup() throws IOException {
        super.setup();
        unmodifiableMap = (org.apache.commons.collections4.map.UnmodifiableMap<Integer, Person>) org.apache.commons.collections4.map.UnmodifiableMap.unmodifiableMap(personsMap);
    }
}
