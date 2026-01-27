package S3112824.model.joularJX.directory.directory;

import S3112824.model.joularJX.directory.measurementDirectory.CallTreeDirectory;
import S3112824.model.joularJX.directory.measurementDirectory.MethodsDirectory;

public class TotalDirectory extends Directory {
    public TotalDirectory(CallTreeDirectory callTreeDirectory, MethodsDirectory methodsDirectory) {
        super(callTreeDirectory, methodsDirectory);
    }
}
