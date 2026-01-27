package S3112824.model.joularJX.directory.measurementDirectory;

import S3112824.model.joularJX.directory.fileInformation.JoularJXFile;

import java.nio.file.Path;
import java.util.List;

public abstract class MeasurementDirectory {


    protected List<JoularJXFile> joularJXFiles;
    protected Path location;


    public MeasurementDirectory(Path location) {
        this.location = location;
    }

    public List<JoularJXFile> getJoularJXFiles() {
        return joularJXFiles;
    }

    public Path getLocation() {
        return location;
    }

    public abstract void generateJoularJXFiles();
}
