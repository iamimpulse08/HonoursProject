package S3112824.model.joularJX.measurement;

import S3112824.model.joularJX.JoularCSVParser;
import S3112824.parser.JoularJXParser;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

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

    File workingDirectory;

    public BenchmarkIteration(long processID, long parentProcessTimestampMillis, File workingDirectory) {
        this.processID = processID;
        this.parentProcessTimestampMillis = parentProcessTimestampMillis;
        this.workingDirectory = workingDirectory;
    }

    public void parseAndWriteAggregates() {

        Path pathOfWorkingDirectory = workingDirectory.toPath();

        List<List<? extends JoularJXDatapoint>> allDatapoints = new ArrayList<>();

        try {
            JoularCSVParser joularCSVParser = new JoularCSVParser();


            try (Stream<Path> files = Files.walk(pathOfWorkingDirectory)) {

                // pre-emptively stop aggregation of method datapoints, because I'd like to group them.
                //List<Path> onlyCSVs = files.filter(Files::isRegularFile).filter(p -> p.toString().endsWith("csv") && !p.toString().contains("methods")).toList();

                Stream<Path> paths = files.filter(Files::isRegularFile).filter(p -> p.toString().endsWith("csv"));
                paths = paths.filter(p -> !p.toString().contains("methods"));
                List<Path> onlyCSVs = paths.toList();

                int filesParsed = 0;
                for (Path csvPath : onlyCSVs) {
                    File fileToParse = csvPath.toFile();

                    allDatapoints.add(joularCSVParser.parseCSV(fileToParse));
                    filesParsed++;
                }
                System.out.println("Parsed " + filesParsed + " files.");
            }
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }
        sortDatapointsIntoFieldValues(allDatapoints);
    }

    private void sortDatapointsIntoFieldValues(List<List<? extends JoularJXDatapoint>> datapoints) {

        /*
        The logic for diving respective methods up, e.g. allRuntimeMethods have attributes regarding power,
         */
        System.out.println(datapoints.size());

    }

    private void sortTotalsIntoFieldValues(List<List<? extends JoularJXDatapoint>> datapoints) {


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
