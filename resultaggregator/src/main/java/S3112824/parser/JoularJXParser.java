package S3112824.parser;

import S3112824.model.joularJX.measurement.BenchmarkIteration;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class JoularJXParser {


    public void parseJoularJXResults(String timestamp) {
        Path directoryPath = Paths.get("./results/joularJX/", timestamp);

        File[] collectionTypes = directoryPath.toFile().listFiles();
        if (collectionTypes == null) {return;}

        for (File collectionTypeDirectory : collectionTypes) {
            directoryPath = Paths.get(collectionTypeDirectory.getPath(), "subtype");
            File[] subTypes = directoryPath.toFile().listFiles();

            if (subTypes == null) {continue;}

            for (File subtypeDirectory : subTypes) {

                File[] softwareLibraries = subtypeDirectory.listFiles();
                if (softwareLibraries == null) {continue;}


                for (File softwareLibrary : softwareLibraries) { // now within ./commons
                    parseSoftwareLibrary(softwareLibrary);
                }
            }
        }
    }

    private void parseSoftwareLibrary(File softwareLibrary) {


        File[] runDirectories = softwareLibrary.listFiles();

        if (runDirectories == null) {return;}

        List<BenchmarkIteration> benchmarkIterations = new ArrayList<>();

        for (File runDirectory : runDirectories) {
            benchmarkIterations.addAll(parseRunDirectory(runDirectory));
        }
    }

    // TODO : Return a list of JoularJXDatapoints
    private List<BenchmarkIteration> parseRunDirectory(File runDirectory) {

        File[] benchmarkIterations = runDirectory.listFiles();
        if (benchmarkIterations == null) {return List.of();}

        ArrayList<BenchmarkIteration> benchmarkIterationList = new ArrayList<>();

        for (File benchmarkIterationDirectory : benchmarkIterations) {

            // benchmark iteration directory is "commons/run-0/<benchmarkIterationName>"
            String benchmarkIterationName = benchmarkIterationDirectory.getName();
            String[] benchmarkIterationNameParts = benchmarkIterationName.split("-");

            BenchmarkIteration benchmarkIteration = new BenchmarkIteration(Long.parseLong(benchmarkIterationNameParts[0]), Long.parseLong(benchmarkIterationNameParts[1]), benchmarkIterationDirectory);
            benchmarkIteration.parseAndWriteAggregates();
            benchmarkIterationList.add(benchmarkIteration);
        }
        return benchmarkIterationList;
    }
}