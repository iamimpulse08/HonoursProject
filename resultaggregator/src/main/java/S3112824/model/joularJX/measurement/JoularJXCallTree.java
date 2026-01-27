package S3112824.model.joularJX.measurement;

import java.math.BigDecimal;
import java.util.List;

public class JoularJXCallTree extends Datapoint {


    public JoularJXCallTree(List<String> methodNames, BigDecimal powerConsumptionJoules) {
        super(methodNames, powerConsumptionJoules);
    }
}
