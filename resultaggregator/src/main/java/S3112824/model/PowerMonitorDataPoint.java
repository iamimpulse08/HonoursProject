package S3112824.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public class PowerMonitorDataPoint extends MeasurementResultDatapoint implements Comparable<PowerMonitorDataPoint>{

    @JsonAlias({"SystemTimeMillisPrecise"})
    @JsonProperty("SystemTimeMillisPrecise")
    Double preciseSystemTime;

    @JsonAlias({"Time"})
    @JsonProperty("timestamp")
    @JsonFormat(pattern = "yyyy/MM/dd'T'HH:mm:ss-SSS")
    LocalDateTime timestamp;

    @JsonAlias({"ThreadName"})
    String threadName;

    @JsonAlias({"MethodName", "Method"})
    String methodName;

    @JsonAlias({"PowerValue", "Value"})
    double powerValue;

    @JsonAlias({"MeasurementUnit", "Unit"})
    String measurementUnit;

    @JsonAlias({"CO2Value", "co2Value"})
    Double co2Value;

    @JsonAlias({"CO2Unit", "co2Unit"})
    String co2Unit;

    // default no args for jackson.
    public PowerMonitorDataPoint() {}

    public PowerMonitorDataPoint(long timestampMillis,
                                 double preciseSystemTime,
                                 LocalDateTime timestamp,
                                 String threadName,
                                 String methodName,
                                 double powerValue,
                                 String measurementUnit,
                                 String co2Unit,
                                 Double co2Value) {
        super();
        this.timestampMillis = timestampMillis;
        this.preciseSystemTime = preciseSystemTime;
        this.timestamp = timestamp;
        this.threadName = threadName;
        this.methodName = methodName;
        this.powerValue = powerValue;
        this.measurementUnit = measurementUnit;
        this.co2Unit = co2Unit;
        this.co2Value = co2Value;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getThreadName() {
        return threadName;
    }

    public void setThreadName(String threadName) {
        this.threadName = threadName;
    }

    public String getMethodName() {
        return methodName;
    }

    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    public double getPowerValue() {
        return powerValue;
    }

    public void setPowerValue(double powerValue) {
        this.powerValue = powerValue;
    }

    public String getMeasurementUnit() {
        return measurementUnit;
    }

    public void setMeasurementUnit(String measurementUnit) {
        this.measurementUnit = measurementUnit;
    }

    public Double getCo2Value() {
        return co2Value;
    }

    public void setCo2Value(Double co2Value) {
        this.co2Value = co2Value;
    }

    public String getCo2Unit() {
        return co2Unit;
    }

    public void setCo2Unit(String co2Unit) {
        this.co2Unit = co2Unit;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof PowerMonitorDataPoint other) {
            return (this.preciseSystemTime.equals(other.powerValue)
                            && this.methodName.equals(other.methodName)
                            && this.threadName.equals(other.threadName)
                            && this.powerValue == other.powerValue);
        }
        else return false;
    }

    @Override
    public int hashCode() {
        return timestampMillis.hashCode();
    }

    @Override
    public int compareTo(PowerMonitorDataPoint o) {
            return getTimestampMillis().compareTo(o.getTimestampMillis());
    }
}
