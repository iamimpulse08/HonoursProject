package S3112824.model.joularJX.measurement;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public abstract class Datapoint {

    List<String> methodNames;
    BigDecimal powerConsumptionJoules;

    Datapoint(List<String> methodNames, BigDecimal powerConsumptionJoules) {
        this.methodNames = methodNames;
        this.powerConsumptionJoules = powerConsumptionJoules;
    }

}
