package S3112824.model.joularJX.xyz;

public class abc {


    /*
    This class needs to have multiple attributes:
    enum ALL, APP

    processID
    processTimestampMillis


    A single List of Datapoints referring to an "all-evolution" datapoint
    which can be structured as the following

    Split the file name by "-"
    String fileNameContents ["joularJX","12468","<methodName>","evolution.csv"]

    All evolution datapoint therefore has the following attributes:
    powerValue : BigDecimal (Read through CSV column 2).
    timestampMillis : Long (Read through CSV column 1).
    processId : Long (from fileNameContents[1]).
    methodName : String (from fileNameContents[2]).


    Organise these datapoints by timestamp, with the method name mapped to powerValue, final fileName should include processID.
     */

    /*
    All runtime datapoint has the following attributes:
    CallTrees: List<CallTree>
    Methods: List<Method>
     */

    /*
    CallTree has the following attributes:
    A list of method names : List<String>
    An associated powerValue: BigDecimal
     */

    /*
    Method has the following attributes:
    A method name : String
    An associated powerValue: BigDecimal
    A timestamp in milliseconds from when the measurement was taken : Long from fileNameContents[
    Process ID : Long

    Methods can be split by "-"
    String fileNameContents ["joularJX", "12468", "<timestamp>", "all", "methods", "power"
    timestampMilliseconds = fileNameContents[2]

     */

/*
    All total datapoint has the following attributes:
    CallTrees: List<CallTree>
    Methods: List<Method>

     Where each CSV within the directory is an aggregated file of all datapoints, with no time unit.

     "all-methods-energy.csv" is mapped MethodName -> PowerValue
*/

    /*
    Additionally this requires "app" datapoints which are filtered from the original by specificing a packagename within the YAML.



     */


}
