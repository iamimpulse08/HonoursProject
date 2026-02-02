package S3112824.parser;

import S3112824.UtilityMethods;
import S3112824.model.joularJX.measurement.BenchmarkIteration;
import S3112824.model.joularJX.measurement.JoularJXDatapoint;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;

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

        try {
            writeResultsToFile(benchmarkIterations);
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void writeResultsToFile(List<BenchmarkIteration> benchmarkIterations) throws IOException {
        for (BenchmarkIteration benchmarkIteration : benchmarkIterations) {

            String aggregatorDir = "results/aggregator";
            String[] parentDirParts = benchmarkIteration.getWorkingDirectory().getParentFile().getPath().split("joularJX/");

            Path outputDir = Path.of(aggregatorDir, parentDirParts[1]);


            List<JoularJXDatapoint> allRuntimeMethodsDatapoints = benchmarkIteration.getAllRuntimeMethodsDatapoints();
            List<JoularJXDatapoint> filteredRuntimeMethodDatapoints = benchmarkIteration.getAppRuntimeMethodsDatapoints();
            List<JoularJXDatapoint> allTotalMethodsDatapoints = benchmarkIteration.getAllTotalMethodsDatapoints();
            List<JoularJXDatapoint> filteredTotalMethodDatapoints = benchmarkIteration.getAppTotalMethodsDatapoints();

            String baseFileName = benchmarkIteration.getProcessID() + "-" + benchmarkIteration.getParentProcessTimestampMillis() + "-";

            if (allRuntimeMethodsDatapoints != null) {
                String outputFileName = baseFileName + "all-runtime-methods" + ".csv";

                Path filePath = outputDir.resolve(outputFileName);
                File outputFile = filePath.toFile();
                Files.createDirectories(outputDir);
                writeDatapointsToSingleFile(allRuntimeMethodsDatapoints, outputFile);
            }

            if (filteredRuntimeMethodDatapoints != null) {
                String outputFileName = baseFileName + "filtered-runtime-methods" + ".csv";

                Path filePath = outputDir.resolve(outputFileName);
                File outputFile = filePath.toFile();
                Files.createDirectories(outputDir);
                writeDatapointsToSingleFile(filteredRuntimeMethodDatapoints, outputFile);
            }

            if (allTotalMethodsDatapoints != null) {
                String outputFileName = baseFileName + "all-total-methods" + ".csv";

                Path filePath = outputDir.resolve(outputFileName);
                File outputFile = filePath.toFile();
                Files.createDirectories(outputDir);
                writeDatapointsToSingleFile(allTotalMethodsDatapoints, outputFile);
            }

            if (filteredTotalMethodDatapoints != null) {
                String outputFileName = baseFileName + "filtered-total-methods" + ".csv";

                Path filePath = outputDir.resolve(outputFileName);
                File outputFile = filePath.toFile();
                Files.createDirectories(outputDir);
                writeDatapointsToSingleFile(filteredTotalMethodDatapoints, outputFile);
            }
        }
    }

    public void writeDatapointsToSingleFile(List<JoularJXDatapoint> listOfJoularJXDatapoints, File outputFile) {

        CsvMapper csvMapper = new CsvMapper();
        CsvSchema.Builder builder = CsvSchema.builder();

        // create a JSONNode to get the column names from
        JoularJXDatapoint firstDatapoint = listOfJoularJXDatapoints.getFirst();
        JsonNode joularJXColumNames = csvMapper.valueToTree(firstDatapoint);
        joularJXColumNames.fieldNames().forEachRemaining(builder::addColumn);

        CsvSchema schema = builder.build().withHeader();
        ObjectWriter writer = csvMapper.writer(schema);





        try {
            writer.writeValue(outputFile, listOfJoularJXDatapoints);
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }

        System.out.println(outputFile);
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
            benchmarkIteration.parseDirectory();
            benchmarkIterationList.add(benchmarkIteration);
        }
        return benchmarkIterationList;
    }
}