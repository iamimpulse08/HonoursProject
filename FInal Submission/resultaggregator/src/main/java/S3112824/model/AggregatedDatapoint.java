package S3112824.model;

import com.fasterxml.jackson.annotation.JsonUnwrapped;

/**
 * This class is a wrapper class for FlightRecorderDataPoint and PowerMonitorDataPoint objects.
 * The objects are mapped to a common timestamp, which is specified under commonTimestampMillis.
 * The FlightRecorderDataPoint object can be null due to sampling when running JFR.
 */
public class AggregatedDatapoint extends MeasurementResultDatapoint {

    @JsonUnwrapped(prefix = "jfr_")
    FlightRecorderDataPoint flightRecorderDataPoint;

    @JsonUnwrapped(prefix = "jpm_")
    PowerMonitorDataPoint powerMonitorDataPoint;

    public AggregatedDatapoint(FlightRecorderDataPoint flightRecorderDataPoint, PowerMonitorDataPoint powerMonitorDataPoint, Long commonTimestampMillis) {
        this.flightRecorderDataPoint = flightRecorderDataPoint;
        this.powerMonitorDataPoint = powerMonitorDataPoint;
        this.timestampMillis = commonTimestampMillis;
    }

    public FlightRecorderDataPoint getFlightRecorderDataPoint() {
        return flightRecorderDataPoint;
    }

    public PowerMonitorDataPoint getPowerMonitorDataPoint() {
        return powerMonitorDataPoint;
    }

    public void setPowerMonitorDataPoint(PowerMonitorDataPoint powerMonitorDataPoint) {
        this.powerMonitorDataPoint = powerMonitorDataPoint;
    }

    public void setFlightRecorderDataPoint(FlightRecorderDataPoint flightRecorderDataPoint) {
        this.flightRecorderDataPoint = flightRecorderDataPoint;
    }
}
