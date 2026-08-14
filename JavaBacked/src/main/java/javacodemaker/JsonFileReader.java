package javacodemaker;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * A simple Java program to read a JSON file and convert its content into a single JSON string.
 */
public class JsonFileReader {

    /**
     * Reads a file from the given file path and returns its content as a String.
     * This method is suitable for reading text-based files like JSON.
     *
     * @param filePath The path to the file to be read.
     * @return The content of the file as a String.
     * @throws IOException If an I/O error occurs reading the file.
     */
    public static String readJsonFileToString(String filePath) throws IOException {
        // Create a Path object from the given file path.
        Path path = Paths.get(filePath);

        // Check if the file exists before attempting to read.
        if (!Files.exists(path)) {
            throw new IOException("File not found at: " + filePath);
        }

        // Use Files.readString() to read the entire file content into a String.
        // This is a simple and efficient way to read small to medium-sized files.
        return Files.readString(path);
    }

    public String readJsonFile() {
        // IMPORTANT: Before running this code, you must create a file named
        // 'example.json' in the root directory of your project (or provide the full path).
        String jsonFilePath = "D:\\javacodemaker\\samplejsonfile.json";
        String jsonString = null;
        try {
            // Read the JSON file and get its content as a string.
            jsonString = readJsonFileToString(jsonFilePath);

            // Print the original content from the file.
            System.out.println("--- Original JSON Content from File ---");
            System.out.println(jsonString);
            System.out.println("----------------------------------------");

        } catch (IOException e) {
            // Handle any file-related errors, such as the file not being found.
            System.err.println("An error occurred while reading the file: " + e.getMessage());
        }
       
        return jsonString;
    }
}
