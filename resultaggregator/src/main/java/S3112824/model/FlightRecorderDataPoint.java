package S3112824.model;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jdk.jfr.EventType;
import jdk.jfr.ValueDescriptor;
import jdk.jfr.consumer.*;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * This class stores all information about the event that took place (which forms the object)
 */
public class FlightRecorderDataPoint extends MeasurementResultDatapoint {


    // a reference back to the recorded event in case of requirement.
    @JsonIgnore
    RecordedEvent recordedEvent;

    // Thread Information
    /**
     * The name of the thread which this event took place on.
     */
    String threadName;
    /**
     * The ID of the thread which this event took place on.
     */
    long threadId;
    /**
     * The ID of the Java thread which this event took place on.
     */
    long threadJavaThreadId;
    /**
     * The OS Thread ID which this event took place on.
     */
    long threadOSThreadId;
    /**
     * Was the event that this event took place on a virtual thread? (Filtering out data which is not relevant to the benchmarking suite?)
     */
    boolean isThisThreadVirtual;

    // Stack Trace Information
    /**
     * A K, V pairing of all fields within the stack trace.
     */
    @JsonIgnore
    List<ValueDescriptor> stackTraceFields;
    /**
     * The stack frames of what was happening during this event execution
     */
    @JsonIgnore
    List<RecordedFrame> stackFrames;

    // Event Type Information
    String eventTypeDescription; // Unsure whether these are useful.
    String eventTypeLabel; // Unsure whether these are useful.

    // Event Information
    /**
     * The name of the event that took place, e.g. jdk.CPULoad
     */
    String eventName;
    /**
     * The duration of the event (I think this is just end - start ?)
     */
    Duration duration;
    /**
     * The time which this event started
     */
    Instant startTime;
    /**
     * The time which this event ended
     */
    Instant endTime;
    /**
     * The fields present within the event, e.g. jvmUser, jvmSystem, machineTotal within jdk.CPULoad, which have a corresponding value 32%, 17%, etc.
     */
    @JsonAnyGetter
    Map<String, Object> fieldsMappingFieldToValue;

    // Thread Group Information
    String threadGroupName;
    String threadGroupParentName;

    // JFR Recording Metadata
    String recordingTimestamp;


    /**
     * Use this constructor to generate a DTO with all fields populated with relevant information about the event,
     * and the timestamp from where the Event originates.
     * @param recordedEvent The JFR event that took place from File.
     * @param recordingTimestamp The timestamp from where the event originated.
     */
    public FlightRecorderDataPoint(RecordedEvent recordedEvent, String recordingTimestamp) {
        // Event Information
        this.recordedEvent = recordedEvent;

        this.duration = recordedEvent.getDuration();
        this.startTime = recordedEvent.getStartTime();
        this.endTime = recordedEvent.getEndTime();
        this.recordingTimestamp = recordingTimestamp;
        this.timestampMillis = this.eventStartTimeInMillis();

        // Stack Trace Information
        RecordedStackTrace stackTrace = recordedEvent.getStackTrace();
        if (stackTrace != null) {
            this.stackTraceFields = stackTrace.getFields();
            this.stackFrames = stackTrace.getFrames();
        }

        // Thread Information
        RecordedThread thread = recordedEvent.getThread();
        RecordedThreadGroup threadGroup;
        if (thread != null) {

            this.threadName = thread.getJavaName();
            this.threadId = thread.getId();
            this.threadJavaThreadId =  thread.getJavaThreadId();
            this.threadOSThreadId = thread.getOSThreadId();
            this.isThisThreadVirtual = thread.isVirtual();
            threadGroup = thread.getThreadGroup();

            if (threadGroup != null) {
                // Maybe interesting information could be displayed about these fields

                this.threadGroupName = threadGroup.getName();
                RecordedThreadGroup parent = threadGroup.getParent();

                if (parent != null) {
                    this.threadGroupParentName = parent.getName();
                }
            }
        }

        // Event Type Information
        EventType eventType = recordedEvent.getEventType();
        if (eventType != null) {
            this.eventName = eventType.getName();
            this.eventTypeLabel = eventType.getLabel();
            this.eventTypeDescription = eventType.getDescription();

            fieldsMappingFieldToValue = extractFieldValueMappings(recordedEvent, eventType);
        }
        // TODO More event type related information, need to discover more.
    }

    private static Map<String, Object> extractFieldValueMappings(RecordedEvent recordedEvent, EventType eventType) {
        List<ValueDescriptor> fields = eventType.getFields();
        Map<String, Object> fieldNameValueMap = new HashMap<>(fields.size());

        // for every field, e.g. jvmUser, jvmSystem, machineTotal within jdk.CPULoad, map the values to the names
        for (ValueDescriptor field : fields) {
            String fieldName = field.getName();
            Object value = recordedEvent.getValue(fieldName);
            fieldNameValueMap.put(fieldName, value != null ? value.toString() : null);
        }
        return fieldNameValueMap;
    }

    /*private static List<Map<String, Object>> extractFieldValueMappings(RecordedEvent recordedEvent, EventType eventType) {
        Map<String, Object> fieldNameAndValue; // one value per map. (wasteful perhaps)
        List<ValueDescriptor> fields = eventType.getFields();
        List<Map<String, Object>> listOfFieldNameValueMap = new ArrayList<>(fields.size()); // initialise with the expected capacity to save on performance.

        // for every field, e.g. jvmUser, jvmSystem, machineTotal within jdk.CPULoad, map the values to the names
        for (ValueDescriptor field : fields) {
            fieldNameAndValue = new HashMap<>(2); // since we only want one mapping per hash, can initalise to 1 or 2

            // Retrieve the field name dynamically and fetch the associated value.
            String fieldName = field.getName();
            Object value = recordedEvent.getValue(fieldName);

            // add this as the only entry (there is definitely a way faster and efficient way to do this).
            fieldNameAndValue.put(fieldName, value != null ? value.toString() : null);
            listOfFieldNameValueMap.add(fieldNameAndValue);
        } // by this point should have a list of K,V pairs between CPULoad: jvmUser, jvmSystem, machineTotal to their values.
        return listOfFieldNameValueMap;
    }*/

    public long eventStartTimeInMillis() {
        return startTime.toEpochMilli();
    }

    public long eventEndTimeInMillis() {
        return endTime.toEpochMilli();
    }

    public long eventDurationInMillis() {
        return duration.toMillis();
    }

    @JsonIgnore
    public RecordedEvent getRecordedEvent() {
        return recordedEvent;
    }

    public String getThreadName() {
        return threadName;
    }

    public long getThreadId() {
        return threadId;
    }

    public long getThreadJavaThreadId() {
        return threadJavaThreadId;
    }

    public long getThreadOSThreadId() {
        return threadOSThreadId;
    }

    public boolean isThisThreadVirtual() {
        return isThisThreadVirtual;
    }

    @JsonIgnore
    public List<ValueDescriptor> getStackTraceFields() {
        return stackTraceFields;
    }

    @JsonIgnore
    public List<RecordedFrame> getStackFrames() {
        return stackFrames;
    }

    public String getEventTypeDescription() {
        return eventTypeDescription;
    }

    public String getEventTypeLabel() {
        return eventTypeLabel;
    }

    public String getEventName() {
        return eventName;
    }

    public Duration getDuration() {
        return duration;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public Map<String, Object> getFieldsMappingFieldToValue() {
        return fieldsMappingFieldToValue;
    }

    public String getThreadGroupName() {
        return threadGroupName;
    }

    public String getThreadGroupParentName() {
        return threadGroupParentName;
    }

    public String getRecordingTimestamp() {
        return recordingTimestamp;
    }

    public void setRecordedEvent(RecordedEvent recordedEvent) {
        this.recordedEvent = recordedEvent;
    }

    public void setThreadName(String threadName) {
        this.threadName = threadName;
    }

    public void setThreadId(long threadId) {
        this.threadId = threadId;
    }

    public void setThreadJavaThreadId(long threadJavaThreadId) {
        this.threadJavaThreadId = threadJavaThreadId;
    }

    public void setThreadOSThreadId(long threadOSThreadId) {
        this.threadOSThreadId = threadOSThreadId;
    }

    public void setThisThreadVirtual(boolean thisThreadVirtual) {
        isThisThreadVirtual = thisThreadVirtual;
    }

    public void setStackTraceFields(List<ValueDescriptor> stackTraceFields) {
        this.stackTraceFields = stackTraceFields;
    }

    public void setStackFrames(List<RecordedFrame> stackFrames) {
        this.stackFrames = stackFrames;
    }

    public void setEventTypeDescription(String eventTypeDescription) {
        this.eventTypeDescription = eventTypeDescription;
    }

    public void setEventTypeLabel(String eventTypeLabel) {
        this.eventTypeLabel = eventTypeLabel;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public void setDuration(Duration duration) {
        this.duration = duration;
    }

    public void setStartTime(Instant startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(Instant endTime) {
        this.endTime = endTime;
    }

    public void setFieldsMappingFieldToValue(Map<String, Object> fieldsMappingFieldToValue) {
        this.fieldsMappingFieldToValue = fieldsMappingFieldToValue;
    }

    public void setThreadGroupName(String threadGroupName) {
        this.threadGroupName = threadGroupName;
    }

    public void setThreadGroupParentName(String threadGroupParentName) {
        this.threadGroupParentName = threadGroupParentName;
    }

    public void setRecordingTimestamp(String recordingTimestamp) {
        this.recordingTimestamp = recordingTimestamp;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof FlightRecorderDataPoint other) {
            return this.eventName.equals(other.eventName)
                    && this.startTime.equals(other.startTime)
                    && this.endTime.equals(other.endTime);
        } else return false;
    }
}
