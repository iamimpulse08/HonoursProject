package S3112824.model.joularJX.directory.measurementDirectory;

import java.nio.file.Path;

public class CallTreeDirectory extends MeasurementDirectory {


    public CallTreeDirectory(Path location) {
        super(location);
    }

    @Override
    public void generateJoularJXFiles() {
        this.joularJXFiles.add(null);
    }

    public void aVoid() {
        joularJXFiles.add(null);
    }
}
