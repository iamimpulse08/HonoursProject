package S3112824.model.joularJX.directory.fileInformation;

import S3112824.model.joularJX.measurement.Datapoint;

import java.util.List;

public class JoularJXFile {

    // file descriptor holds meta-data about a result
    FileDescriptor fileDescriptor;

    // all measurements within the file
    List<Datapoint> datapoints;

    public JoularJXFile(FileDescriptor fileDescriptor, List<Datapoint> datapoints) {
        this.fileDescriptor = fileDescriptor;
        this.datapoints = datapoints;
    }

    public FileDescriptor getFileDescriptor() {
        return fileDescriptor;
    }
    public List<Datapoint> getDatapoints() {
        return datapoints;
    }


}
