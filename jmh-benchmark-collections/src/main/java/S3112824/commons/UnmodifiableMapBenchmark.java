package S3112824.commons;

import S3112824.BenchmarkType.JMHBenchmark;
import S3112824.jsonGeneration.model.Person;
import org.openjdk.jmh.annotations.Setup;

import java.io.IOException;

public class UnmodifiableMapBenchmark extends JMHBenchmark {

    org.apache.commons.collections4.map.UnmodifiableMap<Integer, Person> unmodifiableMap;
    @Setup
    public void setup() throws IOException {
        super.setup();
        unmodifiableMap = (org.apache.commons.collections4.map.UnmodifiableMap<Integer, Person>) org.apache.commons.collections4.map.UnmodifiableMap.unmodifiableMap(personsMap);
    }
}
