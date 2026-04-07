package S3112824.model.joularJX;

import S3112824.model.joularJX.models.JoularJXDatapoint;
import S3112824.parser.JoularJXParser;

import java.util.List;

public class JoularJXList {

    JoularJXParser.DatapointType datapointType;
    List<JoularJXDatapoint> joularJXDatapoints;

    public JoularJXParser.DatapointType getDatapointType() {
        return datapointType;
    }

    public List<JoularJXDatapoint> getJoularJXDatapoints() {
        return joularJXDatapoints;
    }

    public JoularJXList(List<JoularJXDatapoint> datapoints, JoularJXParser.DatapointType datapointType) {
        this.joularJXDatapoints = datapoints;
        this.datapointType = datapointType;
    }

}
