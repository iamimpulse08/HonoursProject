package S3112824.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;

public abstract class MeasurementResultDatapoint {
    public Long getTimestampMillis() {
        return timestampMillis;
    }

    /**
     * The unique start-time of the datapoint being taken.
     */

    @JsonAlias("SystemTimeMillis")
    @JsonProperty("timestampMillis")
    protected Long timestampMillis;

}
