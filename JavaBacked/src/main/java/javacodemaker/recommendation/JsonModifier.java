package javacodemaker.recommendation;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * A utility class that demonstrates how to add and delete elements
 * from a JSON string using the Jackson library.
 */
public class JsonModifier {

    public static void main(String[] args) {
        String jsonInput = "{\n" +
                "    \"Employee\": {\n" +
                "        \"id\": \"3\",\n" +
                "        \"elements\": {\n" +
                "            \"name\": {\n" +
                "                \"id\": \"1\"\n" +
                "            },\n" +
                "            \"salary\": {\n" +
                "                \"id\": \"5\"\n" +
                "            }\n" +
                "        }\n" +
                "    }\n" +
                "}";

        ObjectMapper objectMapper = new ObjectMapper();

        try {
            // Read the JSON string into a mutable JsonNode.
            JsonNode rootNode = objectMapper.readTree(jsonInput);
            
            // Navigate to the "elements" node to make changes.
            JsonNode elementsNode = rootNode.path("Employee").path("elements");
            
            // Check if the node is a mutable ObjectNode before making changes.
            if (elementsNode instanceof ObjectNode) {
                ObjectNode objectNode = (ObjectNode) elementsNode;

                // --- Adding a new element ---
                // Create a new JsonNode for the "age" element.
                ObjectNode ageNode = objectMapper.createObjectNode();
                ageNode.put("id", "5"); // Use id "5" for an int variable
                
                // Add the new "age" node to the "elements" node.
                objectNode.set("age", ageNode);

                // --- Deleting an element ---
                // Remove the "salary" element.
                objectNode.remove("salary");
                
                // Print the modified JSON to the console.
                String modifiedJson = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(rootNode);
                System.out.println("Modified JSON:\n" + modifiedJson);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
