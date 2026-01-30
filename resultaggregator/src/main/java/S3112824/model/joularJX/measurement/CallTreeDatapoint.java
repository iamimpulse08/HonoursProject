package S3112824.model.joularJX.measurement;

import java.util.List;

public class CallTreeDatapoint extends JoularJXDatapoint{

    List<String> callTree;

    public CallTreeDatapoint(long processID, long parentProcessTimestampMillis) {
        super(processID, parentProcessTimestampMillis);
    }

    public List<String> getCallTree() {
        return callTree;
    }
}
