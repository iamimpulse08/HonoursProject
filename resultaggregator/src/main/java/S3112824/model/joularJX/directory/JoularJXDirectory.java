package S3112824.model.joularJX.directory;

import S3112824.model.joularJX.directory.directory.RunTimeDirectory;
import S3112824.model.joularJX.directory.directory.TotalDirectory;

public class JoularJXDirectory {

    RunTimeDirectory runTimeDirectory;
    TotalDirectory totalDirectory;

    public JoularJXDirectory(RunTimeDirectory runTimeDirectory, TotalDirectory totalDirectory) {
        this.runTimeDirectory = runTimeDirectory;
        this.totalDirectory = totalDirectory;
    }

    public RunTimeDirectory getRunTimeDirectory() {
        return runTimeDirectory;
    }

    public TotalDirectory getTotalDirectory() {
        return totalDirectory;
    }
}
