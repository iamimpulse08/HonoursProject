package S3112824.model.joularJX;

import S3112824.model.joularJX.directory.JoularJXDirectory;
import S3112824.model.joularJX.directory.directory.Directory;
import S3112824.model.joularJX.directory.measurementDirectory.MeasurementDirectory;

public class JXParser {

    JoularJXDirectory joularJXDirectory;
    JoularCSVParser joularCSVParser;


    public JXParser(JoularCSVParser joularCSVParser) {
        this.joularCSVParser = joularCSVParser;
    }

    public JoularJXDirectory parse() {



        return joularJXDirectory;
    }

    public JoularJXDirectory getJoularJXDirectory() {
        return joularJXDirectory;
    }

}
