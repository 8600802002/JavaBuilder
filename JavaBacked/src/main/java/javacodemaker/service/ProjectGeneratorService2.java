package javacodemaker.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import javacodemaker.filecreator.JavaFileCreator;
import javacodemaker.service.main.MainGenrator;
import javacodemaker.service.pom.PomGenrator;
import javacodemaker.service.classgenrator.ClassGenrator;
import javacodemaker.service.dtogenrator.DTOGenrator;
import java.io.IOException;
import java.util.Iterator;
import java.util.Map;

public class ProjectGeneratorService2 {
  private static final String INDENT = "    ";
  JavaFileCreator JavaFileCreator = new JavaFileCreator();
  StringBuilder code; // = new StringBuilder();
  ClassGenrator classGenrator = new ClassGenrator();
  DTOGenrator dtogenrator = new DTOGenrator();
  private static String path;

  public String generate(String jsonArchitecture) throws IOException {
    // Use Jackson to parse the JSON string into a tree structure.
    ObjectMapper objectMapper = new ObjectMapper();
    PomGenrator pomGenrator = new PomGenrator();
    JsonNode rootNode = objectMapper.readTree(jsonArchitecture);
    StringBuilder code = new StringBuilder();
    MainGenrator mainGenrator = new MainGenrator();
    // Start the generation process by iterating through the root elements.
    Iterator<Map.Entry<String, JsonNode>> fields = rootNode.fields();
    while (fields.hasNext()) {
      Map.Entry<String, JsonNode> entry = fields.next();
      String elementName = entry.getKey();
      JsonNode elementNode = entry.getValue();
      if (elementName.equalsIgnoreCase("pom")) {
        pomGenrator.genratePOMFile(elementName, elementNode);
      } else if (elementName.equalsIgnoreCase("Main")) {
        mainGenrator.genrateMainFile(elementName, elementNode);
      } else if (elementName.equalsIgnoreCase("dto")){
        dtogenrator.genrateDTO(elementNode);
      } else {
        processElement(elementName, elementNode, code, 0);
      }
    }
    return code.toString();
  }

  private void processElement(String name, JsonNode node, StringBuilder code, int indentLevel) {
    // The id can be nested within a node, so we need to handle this.
    JsonNode idNode = node.get("id");
    if (idNode == null) {
      if (node.has("elements")) {
        processElements(node.get("elements"), code, indentLevel);
      }
      return;
    }
    String id = idNode.asText();
    String currentIndent = INDENT.repeat(indentLevel);
    switch (id) {
            case "0":
              path = path + "/" + name;
              break;
            case "3": // Class
              code = new StringBuilder();
              genrateClass(node, name, indentLevel);
              break;
            case "9":// controller class
              genratingControllerClass(node, name, indentLevel);
              break;
            case "1": // String variable
              code.append(currentIndent).append("private String ").append(name).append(";\n");
              break;
            case "5": // Int variable
              code.append(currentIndent).append("private int ").append(name).append(";\n");
              break;
            case "2": // Public method
              genratingMethod(node,code,name,currentIndent,indentLevel);
              break;
            case "7": // api method in controller class
              genratingAPIMethod(node, code, name, currentIndent, indentLevel);
              break;
            case "8": // If-else statement
              genratingIFCondition(node, code, currentIndent, indentLevel);
              break;
            case "12": // Else block
              if (node.has("elements")) {
                processElements(node.get("elements"), code, indentLevel);
              }
              break;
            case "21": // For loop
              genratingForLoop(node, code, currentIndent, indentLevel);
              break;
            case "11": // System.out.print
              code.append(currentIndent).append("System.out.println(\"").append(name).append("\");\n");
              break;
            default:
              // Handle unknown element types
              System.err.println("Unknown element type with ID: " + id);
              break;
    }
  }

  private void genratingForLoop(JsonNode node, StringBuilder code2, String currentIndent, int indentLevel) {
    String loopVar = node.get("loopVar").asText();
    String loopRange = node.get("loopRange").asText();
    code.append(currentIndent).append("for (int ").append(loopVar).append(" = 0; ").append(loopVar).append(" < ")
        .append(loopRange.split(" to ")[1]).append("; ").append(loopVar).append("++) {\n");
    if (node.has("elements")) {
      processElements(node.get("elements"), code, indentLevel + 1);
    }
    code.append(currentIndent).append("}\n");
  }

  private void genratingIFCondition(JsonNode node, StringBuilder code2, String currentIndent, int indentLevel) {
    String condition = node.get("condition").asText();
    code.append(currentIndent).append("if (").append(condition).append(") {\n");
    if (node.has("elements")) {
      processElements(node.get("elements"), code, indentLevel + 1);
    }
    code.append(currentIndent).append("}");
    // Corrected logic: process the 'else' node as a whole element,
    // which will correctly handle the nested 'for' loop.
    Iterator<Map.Entry<String, JsonNode>> elements11 = node.fields();
    while (elements11.hasNext()) {
      Map.Entry<String, JsonNode> element = elements11.next();
      if (element.getKey().startsWith("else")) {
        code.append(" else {\n");
        processElement("else", node.get(element.getKey()), code, indentLevel + 1);
        code.append(currentIndent).append("}\n");
      }
    }
  }

  private void genratingAPIMethod(JsonNode node, StringBuilder code2, String name, String currentIndent, int indentLevel) {
    // httpmethod //api
    String httpmethod = node.get("httpmethod").asText();
    String api = node.get("api").asText();
    if (httpmethod.equalsIgnoreCase("GET")) {
      // @GetMapping("/{id}")
      code.append(currentIndent).append("@GetMapping(\"").append(api).append("\")\n");
    }
    code.append(currentIndent).append("public ").append("void ").append(name).append("() {\n");
    // Process child elements of the method
    if (node.has("elements")) {
      processElements(node.get("elements"), code, indentLevel + 1);
    }
    // Handle conditional logic if present
    Iterator<Map.Entry<String, JsonNode>> elements1 = node.fields();
    while (elements1.hasNext()) {
      Map.Entry<String, JsonNode> element = elements1.next();
      if (element.getKey().startsWith("if")) {
        processElement("if", node.get(element.getKey()), code, indentLevel + 1);
      }
      if (element.getKey().startsWith("for")) {
        processElement("for", node.get(element.getKey()), code, indentLevel + 1);
      }
    }
    code.append(currentIndent).append("}\n");
  }

  private void genratingMethod(JsonNode node, StringBuilder code, String name, String currentIndent, int indentLevel) {
    String isStatic = node.has("isStatic") && node.get("isStatic").asBoolean() ? "static " : "";
    code.append(currentIndent).append("public ").append(isStatic).append("void ").append(name).append("() {\n");
    // Process child elements of the method
    if (node.has("elements")) {
      processElements(node.get("elements"), code, indentLevel + 1);
    }
    // Handle conditional logic if present
    Iterator<Map.Entry<String, JsonNode>> elements = node.fields();
    while (elements.hasNext()) {
      Map.Entry<String, JsonNode> element = elements.next();
      if (element.getKey().startsWith("if")) {
        processElement("if", node.get(element.getKey()), code, indentLevel + 1);
      }
      if (element.getKey().startsWith("for")) {
        processElement("for", node.get(element.getKey()), code, indentLevel + 1);
      }
    }
    code.append(currentIndent).append("}\n");
  }

  private void genratingControllerClass(JsonNode node, String name, int indentLevel) {
    code = new StringBuilder();
    JsonNode Package1 = node.get("package");
    code.append("package ").append(Package1.asText().replaceAll("/", ".")).append(";\n\n");
    code.append("@RestController\n");
    if (node.has("requestMapping")) {
      String requestmapping = node.get("requestMapping").asText();
      code.append("@RequestMapping(\"").append(requestmapping).append("\")").append("\n");
    }
    code.append("public class ").append(name).append(" {\n\n");
    // Process child elements of the class
    if (node.has("elements")) {
      processElements(node.get("elements"), code, indentLevel + 1);
    }
    code.append("}\n");
    JavaFileCreator.javaFileCreator(code.toString(), name + ".java", Package1.asText());
  }

  public void genrateClass(JsonNode node, String name, int indentLevel) {
    code = new StringBuilder();
    JsonNode Package = node.get("package");
    code.append("package ").append(Package.asText().replaceAll("/", ".")).append(";\n\n");
    code.append("public class ").append(name).append(" {\n\n");
    // Process child elements of the class
    if (node.has("elements")) {
      processElements(node.get("elements"), code, indentLevel + 1);
    }
    code.append("}\n");
    JavaFileCreator.javaFileCreator(code.toString(), name + ".java", Package.asText());
  }

  public void processElements(JsonNode elementsNode, StringBuilder code, int indentLevel) {
    Iterator<Map.Entry<String, JsonNode>> elements = elementsNode.fields();
    while (elements.hasNext()) {
      Map.Entry<String, JsonNode> element = elements.next();
      processElement(element.getKey(), element.getValue(), code, indentLevel);
    }
  }
}
