package S3112824;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

public class UtilityMethods {

    /**
     * This function attempts to create directories from a path, so long as the directory does not already exist.
     *
     * I believe this function follows through all the way, so if the directory already exists, it will not throw an exception.
     *
     * @param directoryPath
     */
    public static void createDirectoryFromPath(Path directoryPath) {
        try {
            if (!Files.exists(directoryPath)) {
                Files.createDirectories(directoryPath);
            }
        }
        catch (Exception e) {
            System.out.println("Tried to create directory: " + directoryPath + " but failed, directory likely exists.");
        }
    }

    public static void createDirectoryFromString(String resultsDirectory) throws IOException {
        Path path = Paths.get(resultsDirectory);

        if (!Files.exists(path)) {
            Files.createDirectories(path);
        }
    }

    public static boolean checkFileExists(Path path) {
        if (!Files.exists(path)) {
            throw new RuntimeException("File does not exist: " + path);
        }
        return true;
    }

    public static List<Path> getAllFilesInDirectory(Path path) {
        List<Path> files;
        try (Stream<Path> stream = Files.list(path)) {
            files = stream
                    .filter(Files::isRegularFile)
                    .toList();
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
        return files;
    }

    /**
     * Appends specified text to the front of the string, spaced with "-".
     * @param path The path to append the timestamp to.
     * @return The path with the timestamp appended to it.
     */
    public static String appendPrefixToString(String path, String prefix) {
        return prefix + "-" + path;
    }
}
