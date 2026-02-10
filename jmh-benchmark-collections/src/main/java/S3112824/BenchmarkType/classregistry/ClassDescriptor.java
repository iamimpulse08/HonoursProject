package S3112824.BenchmarkType.classregistry;

import S3112824.BenchmarkType.BenchmarkType;

public record ClassDescriptor (

        BenchmarkType.Software software,
        BenchmarkType.CollectionType collectionType,
        BenchmarkType.CollectionSubType subType,
        String description,
        Class<?> implementationClass
) {}
