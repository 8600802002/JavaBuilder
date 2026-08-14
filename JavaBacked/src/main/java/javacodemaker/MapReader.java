package javacodemaker;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.HashMap;

/**
 * A utility class to read and parse a Map<String, String> from a JSON file.
 */
public class MapReader {

    /**
     * Reads a JSON file from the given file path and converts its contents
     * into a Map<String, String>.
     *
     * @param filePath The path to the JSON file.
     * @return A Map<String, String> populated with the data from the file.
     * @throws IOException If the file cannot be found or read, or if the JSON is malformed.
     */
    public static Map<String, String> readMapFromFile(String filePath) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        TypeReference<Map<String, String>> typeRef = new TypeReference<Map<String, String>>() {};
        return mapper.readValue(new File(filePath), typeRef);
    }

    public static void main(String[] args) {
        // IMPORTANT: Ensure the JSON file 'data.json' exists in the same directory
        // as your project's root, or provide a full file path.
        String jsonFilePath = "D:\\javacodemaker\\map.json";

        try {
            // Call the static method to read the map from the file.
            Map<String, String> myMap = readMapFromFile(jsonFilePath);

            // Print the contents of the populated map to verify it worked.
            System.out.println("Successfully read the following map from the file:");
            System.out.println(myMap);

        } catch (IOException e) {
            System.err.println("An error occurred while reading the file: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
