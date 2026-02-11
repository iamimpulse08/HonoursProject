package S3112824.BenchmarkType.classregistry;

import S3112824.BenchmarkType.BenchmarkType;
import S3112824.commons.unmodifiablemap.decoratorDefault.Commons_Decorated_next_simpleOps_Integer_Reassign;
import S3112824.commons.unmodifiablemap.decoratorDefault.Commons_Decorated_next_simpleOps_No_Integer_Reassign;
import S3112824.commons.unmodifiablemap.decoratorRemoved.Commons_Removed_Decorator_next_simpleOps_Integer_Reassign;
import S3112824.commons.unmodifiablemap.decoratorRemoved.Commons_Removed_Decorator_next_simpleOps_No_Integer_Reassign;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static S3112824.BenchmarkType.BenchmarkType.CollectionType.MAPS;

public class ClassRegistry {
    private static final Map<Class<?>, ClassDescriptor> REGISTRY_OF_CLASSES = Map.of(

            // COMMONS
            // TODO : Implement Commons Benchmarks
/*            CommonsMaps.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    BenchmarkType.CollectionType.MAPS,
                    BenchmarkType.CollectionSubType.NONE,
                    CommonsMaps.class
            ),
            CommonsSets.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    BenchmarkType.CollectionType.SETS,
                    BenchmarkType.CollectionSubType.NONE,
                    CommonsSets.class
            ),*/
            // GUAVA
/*            ImmutableMapCopyOf.class, new ClassDescriptor(
                    BenchmarkType.Software.GUAVA,
                    BenchmarkType.CollectionType.MAPS,
                    BenchmarkType.CollectionSubType.IMMUTABLE_MAP_COPY_OF,
                    ImmutableMapCopyOf.class // TODO Replace with a more specific class.
            ),*/
            // THE BELOW OPERATIONS ARE VERY SIMPLISTIC.
/*            Commons_mapRandomAccess.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    BenchmarkType.CollectionType.MAPS,
                    BenchmarkType.CollectionSubType.UNMODIFIABLE_ORDERED_MAP_RANDOM_ACCESS,
                    Commons_mapRandomAccess.class
            ),
            Commons_removedDecorator_KeyRandomAccess.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    BenchmarkType.CollectionType.MAPS,
                    BenchmarkType.CollectionSubType.UNMODIFIABLE_ORDERED_MAP_RANDOM_ACCESS_AND_REMOVED_DECORATOR,
                    Commons_removedDecorator_KeyRandomAccess.class
            )*/
            // TODO : Below are the default decorator benchmarks.
/*            Commons_Decorated.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    BenchmarkType.CollectionSubType.UNMODIFIABLE_ORDERED_MAP_DECORATOR,
                    Commons_Decorated.class
            ),
            Commons_Removed_Decorator.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    BenchmarkType.CollectionSubType.UNMODIFIABLE_ORDERED_MAP_REMOVED_DECORATOR,
                    Commons_Removed_Decorator.class
            ),*/
/*            Commons_Removed_Decorator_Additional_Operations.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    BenchmarkType.CollectionSubType.UNMODIFIABLE_ORDERED_MAP_REMOVED_DECORATOR_DOUBLYLINKED_IMPLEMENTATION,
                    Commons_Removed_Decorator_Additional_Operations.class
            )*/

            // TODO : Exclusive operations only: nextKey, previousKey, firstKey, lastKey
            Commons_Decorated_next_simpleOps_No_Integer_Reassign.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    BenchmarkType.CollectionSubType.DECORATED_FIRSTPREVLASTNEXT_NO_INTEGER,
                    "This class benchmarks the performance of the nextKey, previousKey," +
                            " firstKey, lastKey operations. This class is the default implementation, which is decorated." +
                            " This class has an expected behaviour of O(1) for previousKey, nextKey." +
                            " However, this class is expected to have high energy consumption due to the decorator pattern, which adds multiple hops" +
                            " between the decorated class and the underlying map." + "" +
                            " A new theory of mine has been devised between identifying the power consumption / nature of in-lining," +
                            "which is performed by the JVM, allowing insight on this nature through visualisation of JoularJX aggregate results",
                    Commons_Decorated_next_simpleOps_No_Integer_Reassign.class
            ),
            Commons_Removed_Decorator_next_simpleOps_No_Integer_Reassign.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    BenchmarkType.CollectionSubType.UNDECORATED_FIRSTPREVLASTNEXT_NO_INTEGER,
                    "This class benchmarks the performance of nextKey, previousKey," +
                            " firstKEy, lastKey operations. This class is the alternative implementation, which removes the decorator pattern. " +
                            " This class has an expected behaviour of O(1) for previousKey, nextKey operations, while jumping through only 1 hoop to get access to local objects. " +
                            " An alternative design to this implementation (commit: #efb5f1a) is to keep a local store of objects within the Map class itself rather than an additional class object.",
                    Commons_Removed_Decorator_next_simpleOps_No_Integer_Reassign.class
            ),
            Commons_Decorated_next_simpleOps_Integer_Reassign.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    BenchmarkType.CollectionSubType.DECORATED_FIRSTPREVLASTNEXT,
                    "This is the alternative variant, where integer is reassigned.",
                    Commons_Decorated_next_simpleOps_Integer_Reassign.class

            ),
            Commons_Removed_Decorator_next_simpleOps_Integer_Reassign.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    BenchmarkType.CollectionSubType.UNDECORATED_FIRSTPREVLASTNEXT,
                    "This is the alternative variant, where integer is reassigned",
                    Commons_Removed_Decorator_next_simpleOps_Integer_Reassign.class
            )

    );

    private final List<Class<?>> listOfClassesToTest;

    private List<Class<?>> retrieveClassBasedOnBenchmarkType(BenchmarkType benchmarkType) {
        BenchmarkType.CollectionType collectionType = benchmarkType.getCollectionType();
        BenchmarkType.Software softwareType = benchmarkType.getSoftware();
        BenchmarkType.CollectionSubType subType = benchmarkType.getCollectionSubType();
        return resolveBenchmark(softwareType, collectionType, subType);
    }

    /**
     * Creates a ClassRegistry object from a BenchmarkType, which is an Entity class.
     * Upon construction, this class creates a List of classes which are to be run by BenchmarkCore.
     * @param benchmarkType The type of benchmark.
     */
    public ClassRegistry(BenchmarkType benchmarkType) {
        this.listOfClassesToTest = retrieveClassBasedOnBenchmarkType(benchmarkType);
    }

    private List<Class<?>> resolveBenchmark(BenchmarkType.Software software, BenchmarkType.CollectionType collectionType, BenchmarkType.CollectionSubType subType) {

        List<Class<?>> classes = new ArrayList<>();

        for (ClassDescriptor classDescriptor : REGISTRY_OF_CLASSES.values()) {
            if (
                    // for every element, check the passed element against "ALL" for each phase, if it passes, then check next field,
                    (collectionType == BenchmarkType.CollectionType.ALL || classDescriptor.collectionType() == collectionType)
                    && (software == BenchmarkType.Software.ALL || classDescriptor.software() == software)
                    && (subType == BenchmarkType.CollectionSubType.ALL || classDescriptor.subType() == subType)
            )
            {
                classes.add(classDescriptor.implementationClass());
            }
        }
        return classes;
    }

    public List<Class<?>> getBenchmarkClasses() {
        return listOfClassesToTest;
    }

    public ClassDescriptor getDescriptorFromClass(Class<?> inputClass) {
        return REGISTRY_OF_CLASSES.get(inputClass);
    }
}
