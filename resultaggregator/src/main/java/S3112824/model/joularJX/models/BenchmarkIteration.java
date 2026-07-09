package S3112824.model.joularJX.models;

import S3112824.model.joularJX.JoularCSVParser;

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
    List<JoularJXDatapoint> allEvolutionDatapoints;
    List<JoularJXDatapoint> appEvolutionDatapoints;

    // Runtime Datapoints
    List<JoularJXDatapoint> allRuntimeCallTreesDatapoints;
    List<JoularJXDatapoint> allRuntimeMethodsDatapoints;
    List<JoularJXDatapoint> appRuntimeCallTreesDatapoints;
    List<JoularJXDatapoint> appRuntimeMethodsDatapoints;


    // total datapoints
    List<JoularJXDatapoint> appTotalCallTreesDatapoints;
    List<JoularJXDatapoint> appTotalMethodsDatapoints;
    List<JoularJXDatapoint> allTotalCallTreesDatapoints;
    List<JoularJXDatapoint> allTotalMethodsDatapoints;

    File workingDirectory;

    public BenchmarkIteration(long processID, long parentProcessTimestampMillis, File workingDirectory) {
        this.processID = processID;
        this.parentProcessTimestampMillis = parentProcessTimestampMillis;
        this.workingDirectory = workingDirectory;
    }

    public void parseDirectory() {
        sortDatapointsIntoFieldValues(parse());
    }

    /**
     * This method fetches all datapoints from JoularJX / timestamp / * which are raw CSV results created by JoularJX.
     * <p></p>
     *
     *
     * @return
     */
    private List<List<? extends JoularJXDatapoint>> parse() {

        Path pathOfWorkingDirectory = workingDirectory.toPath();

        List<List<? extends JoularJXDatapoint>> allDatapoints = new ArrayList<>();

        try {
            JoularCSVParser joularCSVParser = new JoularCSVParser();


            try (Stream<Path> files = Files.walk(pathOfWorkingDirectory)) {

                // pre-emptively stop aggregation of method datapoints, because I'd like to group them.
                //List<Path> onlyCSVs = files.filter(Files::isRegularFile).filter(p -> p.toString().endsWith("csv") && !p.toString().contains("methods")).toList();

                Stream<Path> paths = files.filter(Files::isRegularFile).filter(p -> p.toString().endsWith("csv"));
                paths = paths.filter(p -> p.toString().contains("methods")); // search for only methods datapoints as the others are not fully implemented yet, but the logic exists.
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

        return allDatapoints;
    }

    private void sortDatapointsIntoFieldValues(List<List<? extends JoularJXDatapoint>> datapoints) {

        /*
        The logic for diving respective methods up, e.g. allRuntimeMethods have attributes regarding power,
         */

        List<JoularJXDatapoint> allRuntimeMethods = new ArrayList<>();
        List<JoularJXDatapoint> appRuntimeMethods = new ArrayList<>();
        List<JoularJXDatapoint> allTotalMethods = new ArrayList<>();
        List<JoularJXDatapoint> appTotalMethods = new ArrayList<>();

        for (List<? extends JoularJXDatapoint> list : datapoints) {

            if (list.isEmpty()) {
                continue;
            }


            boolean fromTotal = list.getFirst().isFromTotalFile;
            boolean filtered = list.getFirst().filtered;

            if (fromTotal && filtered) {
                appTotalMethods.addAll(list);
            }
            else if (fromTotal) {
                allTotalMethods.addAll(list);
            }
            else if (filtered) {
                appRuntimeMethods.addAll(list);
            }
            else {
                allRuntimeMethods.addAll(list);
            }
        }

        this.allRuntimeMethodsDatapoints = allRuntimeMethods;
        this.allTotalMethodsDatapoints = allTotalMethods;
        this.appRuntimeMethodsDatapoints = appRuntimeMethods;
        this.appTotalMethodsDatapoints = appTotalMethods;
        System.out.println("Finished sorting datapoints.");
    }

    /**
     *
     * @return Returns a list of all datapoints for this benchmark iteration.
     */
    public List<List<JoularJXDatapoint>> getAllDatapoints() {
        return List.of(allEvolutionDatapoints, allRuntimeMethodsDatapoints, allRuntimeCallTreesDatapoints, allTotalCallTreesDatapoints, allTotalMethodsDatapoints);
    }

    /**
     *
     * @return Returns a list of all datapoints for this benchmark iteration, excluding the application datapoints.
     */
    public List<List<JoularJXDatapoint>> getAppDatapoints() {
        return List.of(appEvolutionDatapoints, appRuntimeMethodsDatapoints, appRuntimeCallTreesDatapoints, allTotalCallTreesDatapoints, appTotalMethodsDatapoints, appTotalCallTreesDatapoints);
    }

    public List<JoularJXDatapoint> getAllEvolutionDatapoints() {
        return allEvolutionDatapoints;
    }

    public List<JoularJXDatapoint> getAllRuntimeMethodsDatapoints() {
        return allRuntimeMethodsDatapoints;
    }

    public List<JoularJXDatapoint> getAllRuntimeCallTreesDatapoints() {
        return allRuntimeCallTreesDatapoints;
    }

    public List<JoularJXDatapoint> getAllTotalMethodsDatapoints() {
        return allTotalMethodsDatapoints;
    }

    public List<JoularJXDatapoint> getAppEvolutionDatapoints() {
        return appEvolutionDatapoints;
    }

    public List<JoularJXDatapoint> getAppRuntimeMethodsDatapoints() {
        return appRuntimeMethodsDatapoints;
    }

    public List<JoularJXDatapoint> getAppRuntimeCallTreesDatapoints() {
        return appRuntimeCallTreesDatapoints;
    }

    public List<JoularJXDatapoint> getAllTotalCallTreesDatapoints() {
        return allTotalCallTreesDatapoints;
    }

    public List<JoularJXDatapoint> getAppTotalMethodsDatapoints() {
        return appTotalMethodsDatapoints;
    }

    public List<JoularJXDatapoint> getAppTotalCallTreesDatapoints() {
        return appTotalCallTreesDatapoints;
    }

    public long getParentProcessTimestampMillis() {
        return parentProcessTimestampMillis;
    }

    public File getWorkingDirectory() {
        return workingDirectory;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String getOutputDirectory() {
        return outputDirectory;
    }

    public long getProcessID() {
        return processID;
    }
}
