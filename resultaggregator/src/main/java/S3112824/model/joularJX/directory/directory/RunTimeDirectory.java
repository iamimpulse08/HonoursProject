package S3112824.model.joularJX.directory.directory;

import S3112824.model.joularJX.directory.measurementDirectory.CallTreeDirectory;
import S3112824.model.joularJX.directory.measurementDirectory.MethodsDirectory;

public class RunTimeDirectory extends Directory {
    public RunTimeDirectory(CallTreeDirectory callTreeDirectory, MethodsDirectory methodsDirectory) {
        super(callTreeDirectory, methodsDirectory);
    }
}
