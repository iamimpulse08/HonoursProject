package S3112824.parser;

import com.s3112824.aggregator.model.MeasurementResultDatapoint;

import java.nio.file.Path;
import java.util.List;

/**
 * This class is designed so that all methods are implemented by the child classes,
 * ensuring datatypes and parent data structures can use the intermediate type, e.g. ResultParser if desired. (im cooked)
 */
public interface ResultParser {
     /**
      * Implement this method within each child of this class to generate their resultant List of Strings to be written to a CSV file.
      *
      * @param timestamp The timestamp which the results were saved to
      * @param filePath
      */
    List<MeasurementResultDatapoint> parseOutputFileToListOfRespectiveObjects(String timestamp, Path filePath, boolean filterOnlyEnergyPer);
}
