package S3112824.model.joularJX.directory.directory;

import S3112824.model.joularJX.directory.measurementDirectory.CallTreeDirectory;
import S3112824.model.joularJX.directory.measurementDirectory.MethodsDirectory;

public class Directory {

    CallTreeDirectory callTreeDirectory;
    MethodsDirectory methodsDirectory;

    public Directory(CallTreeDirectory callTreeDirectory, MethodsDirectory methodsDirectory) {
        this.callTreeDirectory = callTreeDirectory;
        this.methodsDirectory = methodsDirectory;
    }
}
