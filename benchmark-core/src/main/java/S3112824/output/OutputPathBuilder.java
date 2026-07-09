package S3112824.output;

import S3112824.BenchmarkType.classregistry.ClassDescriptor;
import lombok.Getter;
import lombok.Setter;

import java.nio.file.Path;
import java.util.List;

import static S3112824.UtilityMethods.createDirectoryFromPath;

/**
 * This class is responsible for building the RAW output paths for various utilities.
 *
 * The output of these methods is typically
 *
 * WorkingDir ./ baseTimestamp -> / raw -> / utility
 */
@Getter
public class OutputPathBuilder {


    // base information required to do operations.

    /**
     * The base timestamp of the benchmark run.
     * Formatted: yyyy-MM-dd-HH-mm-ss
     */
    private final String baseTimestamp;

    /**
     * HonoursProject directory (./)
     */
    private final Path workingDir;

    // built paths
    private final Path resultsPath; // base results directory
    private final Path timestampPath; // base timestamped directory
    private final Path rawPath; // raw data directory.

    // TODO : I will continue to use the class descriptor variant, then refactoring this element to be
    // effectively a config file, YAML, or similar ?

    @Setter
    private ClassDescriptor classDescriptor;

    public OutputPathBuilder(String baseTimestamp, Path workingDir) {
        this.baseTimestamp = baseTimestamp;
        this.workingDir = workingDir;

        this.resultsPath = buildResultsPath();
        this.timestampPath = buildTimestampPath();
        this.rawPath = buildRawDataDirectory();
    }

    private Path buildResultsPath() {
        Path resultsPath = workingDir.resolve("results");

        createDirectoryFromPath(resultsPath);
        return resultsPath;
    }

    private Path buildTimestampPath() {
        // build timestamp path once, then use it for all the other methods.
        Path resultsPath = buildResultsPath().resolve(baseTimestamp);

        createDirectoryFromPath(resultsPath);
        return resultsPath;
    }

    private Path buildRawDataDirectory() {
        Path rawPath = timestampPath.resolve("raw");

        createDirectoryFromPath(rawPath);
        return rawPath;
    }

    public Path buildJoularJXOutputPath() {
        return rawPath.resolve("joularJX");
    }

    public Path buildAsyncProfilerOutputPath() {
        return rawPath.resolve("asyncProfiler");
    }

    public Path buildJMHOutputPath() {
        return rawPath.resolve("jmh");
    }


}
