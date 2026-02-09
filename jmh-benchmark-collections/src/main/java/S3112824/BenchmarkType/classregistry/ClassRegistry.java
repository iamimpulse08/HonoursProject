package S3112824.BenchmarkType.classregistry;

import S3112824.BenchmarkType.BenchmarkType;
import S3112824.commons.unmodifiablemap.decoratorDefault.Commons_Decorated;
import S3112824.commons.unmodifiablemap.decoratorDefault.Commons_Decorated_nextprevlastfirst;
import S3112824.commons.unmodifiablemap.decoratorDefault.jmh_generated.Commons_Decorated_decoratedFirstKeySequentialAccess_jmhTest;
import S3112824.commons.unmodifiablemap.decoratorRemoved.Commons_Removed_Decorator;
import S3112824.commons.unmodifiablemap.decoratorRemoved.Commons_Removed_Decorator_Additional_Operations;
import S3112824.commons.unmodifiablemap.decoratorRemoved.Commons_Removed_Decorator_nextprevlastfirst;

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
            ),
            Commons_Removed_Decorator_Additional_Operations.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    BenchmarkType.CollectionSubType.UNMODIFIABLE_ORDERED_MAP_REMOVED_DECORATOR_DOUBLYLINKED_IMPLEMENTATION,
                    Commons_Removed_Decorator_Additional_Operations.class
            ),*/

            // TODO : Exclusive operations only: nextKey, previousKey, firstKey, lastKey
            Commons_Decorated_nextprevlastfirst.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    BenchmarkType.CollectionSubType.DECORATED_FIRSTPREVLASTNEXT,
                    Commons_Decorated_nextprevlastfirst.class
            ),
            Commons_Removed_Decorator_nextprevlastfirst.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    BenchmarkType.CollectionSubType.UNDECORATED_FIRSTPREVLASTNEXT,
                    Commons_Removed_Decorator_nextprevlastfirst.class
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
