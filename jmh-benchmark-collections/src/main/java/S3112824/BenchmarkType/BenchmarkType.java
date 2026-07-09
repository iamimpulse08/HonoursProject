package S3112824.BenchmarkType;

/**
 * This class resolves three strings within its constructor to provide information about the type of benchmark that is being run.
 * This class is effectively a one-time-use DTO, which keeps record of classes to benchmark.
 */
public class BenchmarkType {

    private Software software;
    private CollectionType collectionType;
    private CollectionSubType collectionSubType;

    public enum CollectionSubType {
        IMMUTABLE_MAP_COPY_OF("IMMUTABLE_MAP_COPY_OF"),
        IMMUTABLE_SORTED("ORDERED"),
        UNMODIFIABLE_MAP("UNMODIFIABLE_MAP"),
        ALL("ALL"),
        NONE("NONE"),
        UNMODIFIABLE_ORDERED_MAP_REMOVED_DECORATOR("UNMODIFIABLE_ORDERED_MAP_REMOVED_DECORATOR"),
        UNMODIFIABLE_ORDERED_MAP_DECORATOR("UNMODIFIABLE_ORDERED_MAP_DECORATOR"),
        UNMODIFIABLE_ORDERED_MAP_REMOVED_DECORATOR_DOUBLYLINKED_IMPLEMENTATION("UNMODIFIABLE_ORDERED_MAP_REMOVED_DECORATOR_DOUBLYLINKED_IMPLEMENTATION"),
        DECORATED_FIRSTPREVLASTNEXT("DECORATED_FIRSTPREVLASTNEXT"),
        UNDECORATED_FIRSTPREVLASTNEXT("REMOVED_DECORATOR_FIRSTPREVLASTNEXT"),
        DECORATED_FIRSTPREVLASTNEXT_NO_INTEGER("DECORATED_FIRSTPREVLASTNEXT_NO_INTEGER"),
        UNDECORATED_FIRSTPREVLASTNEXT_NO_INTEGER("UNDECORATED_FIRSTPREVLASTNEXT_NO_INTEGER"),
        ;
        // NO IDEA

        public final String spelling;

        CollectionSubType(String spelling) {
            this.spelling = spelling;
        }
    }

    public enum Software {
        GUAVA("GUAVA"),
        COMMONS("COMMONS"),
        BASE("BASE"),
        ALL("ALL");

        public final String spelling;

        Software(String spelling) {
            this.spelling = spelling;
        }
    }

    public enum CollectionType {
        MAPS("MAPS"),
        SETS("SETS"),
        ALL("ALL");

        public final String spelling;

        CollectionType(String spelling) {
            this.spelling = spelling;
        }
    }

    private Software getBenchmarkSoftware(String softwareName) {
        for (Software software : Software.values()) {
            if (software.spelling.equals(softwareName)) {
                return software;
            }
        }
        // Assume the user wants to run all.
        return Software.ALL;
    }

    private CollectionType getBenchmarkCollectionType(String desiredCollection) {

        for (CollectionType collectionType : CollectionType.values()) {
            if (collectionType.spelling.equals(desiredCollection)) {
                return collectionType;
            }
        }
        return CollectionType.ALL;
    }

    private CollectionSubType getBenchmarkCollectionSubType(String desiredSubType) {
        for (CollectionSubType subType : CollectionSubType.values()) {
            if (subType.spelling.equals(desiredSubType)) {
                return subType;
            }
        }
        return CollectionSubType.ALL;
    }

    public BenchmarkType(String softwareName, String desiredCollection, String collectionSubtype) {
        parseBenchmarkRequirements(softwareName, desiredCollection, collectionSubtype);
    }

    public void parseBenchmarkRequirements(String softwareName, String desiredCollection, String collectionSubtype) {
        this.software = getBenchmarkSoftware(softwareName);
        this.collectionType = getBenchmarkCollectionType(desiredCollection);
        this.collectionSubType = getBenchmarkCollectionSubType(collectionSubtype);
    }

    public Software getSoftware() {
        return software;
    }

    public CollectionType getCollectionType() {
        return collectionType;
    }

    public CollectionSubType getCollectionSubType() {
        return collectionSubType;
    }
}
