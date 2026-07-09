package S3112824.BenchmarkType.classregistry;

import S3112824.BenchmarkType.BenchmarkType;
import S3112824.commons.unmodifiablemap.decoratorDefault.alternativedesign.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static S3112824.BenchmarkType.BenchmarkType.CollectionSubType.UNMODIFIABLE_ORDERED_MAP_DECORATOR;
import static S3112824.BenchmarkType.BenchmarkType.CollectionSubType.UNMODIFIABLE_ORDERED_MAP_REMOVED_DECORATOR;
import static S3112824.BenchmarkType.BenchmarkType.CollectionType.MAPS;

public class ClassRegistry {
    private static final Map<Class<?>, ClassDescriptor> REGISTRY_OF_CLASSES = Map.of(
            // TODO : Exclusive operations only: nextKey, previousKey, firstKey, lastKey
/*            Commons_Decorated_next_simpleOps_No_Integer_Reassign.class, new ClassDescriptor(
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
            ),*/
            // TODO : Below is a reimplementation of the original classes as I felt it was getting far too cluttered.
/*            Commons_Decorated.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_DECORATOR,
                    "The original implementation filled with all methods to analyse",
                    Commons_Decorated.class
            ),
            Commons_Removed_Decorator.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_REMOVED_DECORATOR,
                    "The original implementation filled with all required methods to analyse",
                    Commons_Removed_Decorator.class
            ),*/
            // TODO : Below is the implementation of the original classes, with JIT enabled / disabled on each to test the impact of certain JIT features on energy consumption.
/*            Commons_Removed_Decorator_Disable_Inline.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_REMOVED_DECORATOR,
                    "This is the original implementation with DONT INLINE as the Compiler control flag.",
                    Commons_Removed_Decorator_Disable_Inline.class
            ),
            Commons_Decorated_Jit_Disable_Inline.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_DECORATOR,
                    "This is the original implementation with DONT INLINE as the Compiler control flag",
                    Commons_Decorated_Jit_Disable_Inline.class
            ),
            Commons_Decorated_Jit_Force_Inline.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_DECORATOR,
                    "This is the original implementation with INLINE as the Compiler control flag.",
                    Commons_Decorated_Jit_Force_Inline.class
            ),
            Commons_Removed_Decorator_Force_Inline.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_DECORATOR,
                    "This is the original implementation with INLINE as the Compiler control flag.",
                    Commons_Removed_Decorator_Force_Inline.class
            ),*/
            // TODO : Below is the implementation of the original classes, with JIT enabled / disabled on each to test the impact of certain JIT features on energy consumption.
            // TODO : Additionally, this class features a primitive array for pre-generated lookup indexes.
/*            Commons_Removed_Decorator_Force_Inline_Primitive.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_DECORATOR,
                    "This implementation uses primative ints within the pre-generated lookup indexes to check whether Integer.valueOf is a product of JIT, or the benchmark experiment," +
                            "and attempts to isolate the reason why .values() no longer exists within the removed decorator results, but power consumption is increased within valueOf()",
                    Commons_Removed_Decorator_Force_Inline_Primitive.class
            ),
            Commons_Removed_Decorator_Disable_Inline_Primitive.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_DECORATOR,
                    "This implementation uses primative ints within the pre-generated lookup indexes to check whether Integer.valueOf is a product of JIT, or the benchmark experiment," +
                            "and attempts to isolate the reason why .values() no longer exists within the removed decorator results, but power consumption is increased within valueOf()",
                    Commons_Removed_Decorator_Disable_Inline_Primitive.class
            ),
            Commons_Decorated_Jit_Disable_Inline_Primitive.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_DECORATOR,
                    "This implementation uses primative ints within the pre-generated lookup indexes to check whether Integer.valueOf is a product of JIT, or the benchmark experiment," +
                            "and attempts to isolate the reason why .values() no longer exists within the removed decorator results, but power consumption is increased within valueOf()",
                    Commons_Decorated_Jit_Disable_Inline_Primitive.class
            ),
            Commons_Decorated_Jit_Force_Inline_Primitive.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_DECORATOR,
                    "This implementation uses primative ints within the pre-generated lookup indexes to check whether Integer.valueOf is a product of JIT, or the benchmark experiment," +
                            "and attempts to isolate the reason why .values() no longer exists within the removed decorator results, but power consumption is increased within valueOf()",
                    Commons_Decorated_Jit_Force_Inline_Primitive.class
            ),*/
            // TODO : Below is the implementation of the original classes, with JIT enabled / disabled on each to test the impact of certain JIT features on energy consumption.
            // TODO : Additionally, this class features a primitive array for pre-generated lookup indexes.
            // TODO : Additionally, this class features modulus removed from within the method calculation.
/*            Commons_Decorated_Primitive_ModulusRemoved.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_DECORATOR,
                    "This implementation uses primative ints within the pre-generated lookup indexes to check whether Integer.valueOf is a product of JIT, or the benchmark experiment," +
                            "and attempts to isolate the reason why .values() no longer exists within the removed decorator results, but power consumption is increased within valueOf()" +
                            "Additionally, this implementation removes modulus from within the method calculation in an attempt to prove whether energy consumption is difference, not being a result of this operation",
                    Commons_Decorated_Primitive_ModulusRemoved.class
            ),
            Commons_Removed_Decorator_Primitive_ModulusRemoved.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_DECORATOR,
                    "This implementation uses primative ints within the pre-generated lookup indexes to check whether Integer.valueOf is a product of JIT, or the benchmark experiment," +
                            "and attempts to isolate the reason why .values() no longer exists within the removed decorator results, but power consumption is increased within valueOf()" +
                            "Additionally, this implementation removes modulus from within the method calculation in an attempt to prove whether energy consumption is difference, not being a result of this operation",
                    Commons_Removed_Decorator_Primitive_ModulusRemoved.class
            ),*/
/*            Commons_Decorated_Primitive_ModulusRemoved_ExperimentalJIT1.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_DECORATOR,
                    "This implementation uses primative ints within the pre-generated lookup indexes to check whether Integer.valueOf is a product of JIT, or the benchmark experiment," +
                            "and attempts to isolate the reason why .values() no longer exists within the removed decorator results, but power consumption is increased within valueOf()" +
                            "Additionally, this implementation removes modulus from within the method calculation in an attempt to prove whether energy consumption is difference, not being a result of this operation",
                    Commons_Decorated_Primitive_ModulusRemoved_ExperimentalJIT1.class
            ),
            Commons_Removed_Decorator_Primitive_ModulusRemoved_ExperimentalJIT1.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_DECORATOR,
                    "This implementation uses primative ints within the pre-generated lookup indexes to check whether Integer.valueOf is a product of JIT, or the benchmark experiment," +
                            "and attempts to isolate the reason why .values() no longer exists within the removed decorator results, but power consumption is increased within valueOf()" +
                            "Additionally, this implementation removes modulus from within the method calculation in an attempt to prove whether energy consumption is difference, not being a result of this operation",
                    Commons_Removed_Decorator_Primitive_ModulusRemoved_ExperimentalJIT1.class
            )*/
/*            Commons_Decorated_Primitive_ModulusRemoved_DisableJIT.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_DECORATOR,
                    "This implementation uses primitive ints within the pre-generated lookup indexes to check whether Integer.valueOf is a product of JIT, or the benchmark experiment," +
                            "and attempts to isolate the reason why .values() no longer exists within the removed decorator results, but power consumption is increased within valueOf()" +
                            "Additionally, this implementation removes modulus from within the method calculation in an attempt to prove whether energy consumption is difference, not being a result of this operation",
                    Commons_Decorated_Primitive_ModulusRemoved_DisableJIT.class
            ),
            Commons_Removed_Decorator_Primitive_ModulusRemoved_DisableJIT.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_DECORATOR,
                    "This implementation uses primitive ints within the pre-generated lookup indexes to check whether Integer.valueOf is a product of JIT, or the benchmark experiment," +
                            "and attempts to isolate the reason why .values() no longer exists within the removed decorator results, but power consumption is increased within valueOf()" +
                            "Additionally, this implementation removes modulus from within the method calculation in an attempt to prove whether energy consumption is difference, not being a result of this operation",
                    Commons_Removed_Decorator_Primitive_ModulusRemoved_DisableJIT.class
            )*/
/*            Commons_Decorated_Primitive_ModulusRemoved_Layer1.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_DECORATOR,
                    "This implementation uses primative ints within the pre-generated lookup indexes to check whether Integer.valueOf is a product of JIT, or the benchmark experiment," +
                            "and attempts to isolate the reason why .values() no longer exists within the removed decorator results, but power consumption is increased within valueOf()" +
                            "Additionally, this implementation removes modulus from within the method calculation in an attempt to prove whether energy consumption is difference, not being a result of this operation" +
                            "Additionally, this variant is testing the underlying affect of method chains, which is effectively measuring whether most of the change is down to the level of dispatch calls," +
                            "rather than the underlying logic",
                    Commons_Decorated_Primitive_ModulusRemoved_Layer1.class
            ),
            Commons_Decorated_Primitive_ModulusRemoved_Layer2.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_DECORATOR,
                    "This implementation uses primative ints within the pre-generated lookup indexes to check whether Integer.valueOf is a product of JIT, or the benchmark experiment," +
                            "and attempts to isolate the reason why .values() no longer exists within the removed decorator results, but power consumption is increased within valueOf()" +
                            "Additionally, this implementation removes modulus from within the method calculation in an attempt to prove whether energy consumption is difference, not being a result of this operation" +
                            "Additionally, this variant is testing the underlying affect of method chains, which is effectively measuring whether most of the change is down to the level of dispatch calls," +
                            "rather than the underlying logic",
                    Commons_Decorated_Primitive_ModulusRemoved_Layer2.class
            ),
            Commons_Decorated_Primitive_ModulusRemoved_Layer3.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_DECORATOR,
                    "This implementation uses primative ints within the pre-generated lookup indexes to check whether Integer.valueOf is a product of JIT, or the benchmark experiment," +
                            "and attempts to isolate the reason why .values() no longer exists within the removed decorator results, but power consumption is increased within valueOf()" +
                            "Additionally, this implementation removes modulus from within the method calculation in an attempt to prove whether energy consumption is difference, not being a result of this operation" +
                            "Additionally, this variant is testing the underlying affect of method chains, which is effectively measuring whether most of the change is down to the level of dispatch calls," +
                            "rather than the underlying logic",
                    Commons_Decorated_Primitive_ModulusRemoved_Layer3.class
            ),
            Commons_Decorated_Primitive_ModulusRemoved_Layer4.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_DECORATOR,
                    "This implementation uses primative ints within the pre-generated lookup indexes to check whether Integer.valueOf is a product of JIT, or the benchmark experiment," +
                            "and attempts to isolate the reason why .values() no longer exists within the removed decorator results, but power consumption is increased within valueOf()" +
                            "Additionally, this implementation removes modulus from within the method calculation in an attempt to prove whether energy consumption is difference, not being a result of this operation" +
                            "Additionally, this variant is testing the underlying affect of method chains, which is effectively measuring whether most of the change is down to the level of dispatch calls," +
                            "rather than the underlying logic",
                    Commons_Decorated_Primitive_ModulusRemoved_Layer4.class
            )*/
/*            Apache_Primitive_ModulusRemoved_Decoration.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_DECORATOR,
                    "This implementation tests base primitive ints with pre-generated mod ops.",
                    Apache_Primitive_ModulusRemoved_Decoration.class
            ),
            Apache_Primitive_ModulusRemoved_DirectAccess.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_REMOVED_DECORATOR,
                    "This implementation tests arbitrary removal of decoration, by isolating specifc Bytecode operations.",
                    Apache_Primitive_ModulusRemoved_DirectAccess.class
            ),
            Apache_Primitive_ModulusRemoved_DirectAccess_NoSuperClass.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_REMOVED_DECORATOR,
                    "This implementation tests arbitrary removal of decoration, by isolating bytecode ops, and removes 1 layer of decoration.",
                    Apache_Primitive_ModulusRemoved_DirectAccess_NoSuperClass.class
            ),
            Apache_Primitive_ModulusRemoved_DirectAccess_NoSuperClass_ConcreteTyped.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_REMOVED_DECORATOR,
                    "As above, but removes InvokeInterface from the equation by concretely typing.",
                    Apache_Primitive_ModulusRemoved_DirectAccess_NoSuperClass_ConcreteTyped.class
            ),
            My_Primitive_ModulusRemoved_DirectAccess.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_REMOVED_DECORATOR,
                    "My implementation, as the alogrithms are fundamentlly different. It is identical to the previous 'Undecorated' variant.",
                    My_Primitive_ModulusRemoved_DirectAccess.class
            ),
            My_Primitive_ModulusRemoved_Decoration.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_REMOVED_DECORATOR,
                    "My implementation, with 1 layer of decoration attached.",
                    My_Primitive_ModulusRemoved_Decoration.class
            ),
            My_Primitive_ModulusRemoved_Decoration_4Layer.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_REMOVED_DECORATOR,
                    "My implementation, with 4 layers of decoration attached.",
                    My_Primitive_ModulusRemoved_Decoration_4Layer.class
            )*/
/*            My_Primitive_ModulusRemoved_DirectAccess_Disable_Inline.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_REMOVED_DECORATOR,
                    "My implementation, as the alogrithms are fundamentlly different. It is identical to the previous 'Undecorated' variant.",
                    My_Primitive_ModulusRemoved_DirectAccess_Disable_Inline.class
            ),
            My_Primitive_ModulusRemoved_Decoration_Disable_Inline.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_REMOVED_DECORATOR,
                    "My implementation, with 1 layer of decoration attached.",
                    My_Primitive_ModulusRemoved_Decoration_Disable_Inline.class
            ),
            Apache_Primitive_ModulusRemoved_Decoration_Disable_Inline.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_DECORATOR,
                    "This implementation tests base primitive ints with pre-generated mod ops.",
                    Apache_Primitive_ModulusRemoved_Decoration_Disable_Inline.class
            ),
            Apache_Primitive_ModulusRemoved_DirectAccess_Disable_Inline.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_REMOVED_DECORATOR,
                    "This implementation tests arbitrary removal of decoration, by isolating specifc Bytecode operations.",
                    Apache_Primitive_ModulusRemoved_DirectAccess_Disable_Inline.class
            )*/
            Apache_Decoration.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_DECORATOR,
                    "Base implementation, no primitive, no modremoval re-implemenation",
                    Apache_Decoration.class
            ),
            Apache_ModulusRemoved_Decoration.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_DECORATOR,
                    "Base implementation, no primitive",
                    Apache_ModulusRemoved_Decoration.class
            ),
            Apache_Primitive_Decoration.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_DECORATOR,
                    "Base Implementation, no modremoval re-implemenation",
                    Apache_Primitive_Decoration.class
            ),
            Apache_Primitive_ModulusRemoved_Decoration.class, new ClassDescriptor(
                    BenchmarkType.Software.COMMONS,
                    MAPS,
                    UNMODIFIABLE_ORDERED_MAP_DECORATOR,
                    "Base implementation",
                    Apache_Primitive_ModulusRemoved_Decoration.class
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
