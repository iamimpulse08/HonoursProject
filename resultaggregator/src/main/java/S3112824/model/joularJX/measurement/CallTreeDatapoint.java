package S3112824.model.joularJX.measurement;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CallTreeDatapoint extends JoularJXDatapoint{

    List<String> callTree;

    public CallTreeDatapoint(long parentProcessID, long parentProcessTimestampMillis, Path originalFileName) {
        super(parentProcessID, parentProcessTimestampMillis, originalFileName);
        this.callTree = new ArrayList<>();
    }

    public List<String> getCallTree() {
        return callTree;
    }

    public void addToCallTree(String callTree) {
        this.callTree.add(callTree);
    }
}
