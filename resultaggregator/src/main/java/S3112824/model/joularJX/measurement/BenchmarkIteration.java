package S3112824.model.joularJX.measurement;

import S3112824.model.joularJX.JoularCSVParser;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class BenchmarkIteration {

    long processID;
    long parentProcessTimestampMillis;
    String timestamp;
    String outputDirectory;

    // evolution datapoints
    List<EvolutionDatapoint> allEvolutionDatapoints;
    List<EvolutionDatapoint> appEvolutionDatapoints;

    // Runtime Datapoints
    List<CallTreeDatapoint> allRuntimeCallTreesDatapoints;
    List<GenericDatapoint> allRuntimeMethodsDatapoints;
    List<CallTreeDatapoint> appRuntimeCallTreesDatapoints;
    List<GenericDatapoint> appRuntimeMethodsDatapoints;


    // total datapoints
    List<CallTreeDatapoint> appTotalCallTreesDatapoints;
    List<GenericDatapoint> appTotalMethodsDatapoints;
    List<CallTreeDatapoint> allTotalCallTreesDatapoints;
    List<GenericDatapoint> allTotalMethodsDatapoints;


    public BenchmarkIteration(long processID, long parentProcessTimestampMillis) {
        this.processID = processID;
        this.parentProcessTimestampMillis = parentProcessTimestampMillis;
    }

    public void parseAndWriteAggregates() {

    }

    /**
     *
     * @return Returns a list of all datapoints for this benchmark iteration.
     */
    public List<List<? extends JoularJXDatapoint>> getAllDatapoints() {
        return List.of(allEvolutionDatapoints, allRuntimeMethodsDatapoints, allRuntimeCallTreesDatapoints, allTotalCallTreesDatapoints, allTotalMethodsDatapoints);
    }

    /**
     *
     * @return Returns a list of all datapoints for this benchmark iteration, excluding the application datapoints.
     */
    public List<List<? extends JoularJXDatapoint>> getAppDatapoints() {
        return List.of(appEvolutionDatapoints, appRuntimeMethodsDatapoints, appRuntimeCallTreesDatapoints, allTotalCallTreesDatapoints, appTotalMethodsDatapoints, appTotalCallTreesDatapoints);
    }

    public long getParentProcessTimestampMillis() {
        return parentProcessTimestampMillis;
    }

    public long getProcessID() {
        return processID;
    }
}
