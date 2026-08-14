package javacodemaker.recommendation;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.Iterator;
import java.util.Map;

/**
 * A utility class that demonstrates how to add and delete elements
 * from a JSON string, and also how to compare two JSON structures
 * to find their differences.
 */
public class JsonCompare {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    public static void main(String[] args) {
        String jsonInput1 = "{\n" +
                "    \"Employee\": {\n" +
                "        \"id\": \"2\",\n" +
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

        String jsonInput2 = "{\n" +
                "    \"Employee\": {\n" +
                "        \"id\": \"3\",\n" +
                "        \"elements\": {\n" +
                "            \"name\": {\n" +
                "                \"id\": \"1\"\n" +
                "            },\n" +
                "            \"age\": {\n" +
                "                \"id\": \"5\"\n" +
                "            }\n" +
                "        }\n" +
                "    }\n" +
                "}";

        try {
            System.out.println("--- Comparing JSON Structures ---");
            JsonNode jsonNode1 = OBJECT_MAPPER.readTree(jsonInput1);
            JsonNode jsonNode2 = OBJECT_MAPPER.readTree(jsonInput2);
            compareJson(jsonNode1, jsonNode2, "");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Recursively compares two JSON nodes and prints the differences.
     * @param node1 The first JSON node to compare.
     * @param node2 The second JSON node to compare.
     * @param path The path of the current node for better readability in output.
     */
    private static void compareJson(JsonNode node1, JsonNode node2, String path) {
        if (node1.equals(node2)) {
            return; // Nodes are identical, no need to proceed further.
        }

        if (node1.isObject() && node2.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> fields1 = node1.fields();
            while (fields1.hasNext()) {
                Map.Entry<String, JsonNode> entry1 = fields1.next();
                String key = entry1.getKey();
                JsonNode value1 = entry1.getValue();
                JsonNode value2 = node2.get(key);

                if (value2 == null) {
                    System.out.println("Node missing in second JSON: " + path + "." + key);
                } else {
                    compareJson(value1, value2, path + "." + key);
                }
            }

            Iterator<Map.Entry<String, JsonNode>> fields2 = node2.fields();
            while (fields2.hasNext()) {
                Map.Entry<String, JsonNode> entry2 = fields2.next();
                String key = entry2.getKey();
                if (node1.get(key) == null) {
                    System.out.println("Node added in second JSON: " + path + "." + key);
                }
            }
        } else if (node1.isArray() && node2.isArray()) {
            // Note: This is a simplified array comparison.
            // It will check for size differences and compare elements at the same index.
            // It does not handle reordering.
            if (node1.size() != node2.size()) {
                System.out.println("Array size differs at " + path);
            }
            int minSize = Math.min(node1.size(), node2.size());
            for (int i = 0; i < minSize; i++) {
                compareJson(node1.get(i), node2.get(i), path + "[" + i + "]");
            }
        } else {
            // Primitive types or different node types.
            System.out.println("Values differ at " + path + ": " + node1.toString() + " vs " + node2.toString());
        }
    }
}
