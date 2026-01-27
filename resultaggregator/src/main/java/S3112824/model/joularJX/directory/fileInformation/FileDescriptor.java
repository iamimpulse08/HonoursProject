package S3112824.model.joularJX.directory.fileInformation;

public class FileDescriptor {


    String processId;
    String timestamp;

    String fileMetadataSeparator = "-";



    public FileDescriptor(String processId, String timestamp) {
        this.processId = processId;
        this.timestamp = timestamp;
    }
}
