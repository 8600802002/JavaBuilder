package javacodemaker.service.dtogenrator;

import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;

import com.fasterxml.jackson.databind.JsonNode;

import javacodemaker.filecreator.JavaFileCreator;

public class DTOGenrator {
  String INDENT = "   ";

  public void genrateDTO(JsonNode elementNode) {
    JavaFileCreator javaFileCreator = new JavaFileCreator();
    
    String Package = elementNode.get("package").asText().replace("/", ".");
    JsonNode node = elementNode.get("elements");
    int indentLevel = 0;
    
    Iterator<Map.Entry<String, JsonNode>> fields = node.fields();
    while (fields.hasNext()) {
      Map.Entry<String, JsonNode> entry = fields.next();
      String className = entry.getKey();
      JsonNode classNode = entry.getValue();
      StringBuilder code = new StringBuilder();
      code.append("package ").append(Package).append(";\n\n");
      
      code.append("public class ").append(className).append("{\n\n");
      Iterator<Map.Entry<String, JsonNode>> classfields = classNode.fields();
      while (classfields.hasNext()) {
        Entry<String, JsonNode> classentry = classfields.next();
        String variable = classentry.getKey();
        String type = classentry.getValue().asText();
        String currentIndent = INDENT.repeat(indentLevel);
        if (type.equalsIgnoreCase("string")) {
          code.append(currentIndent).append("String ").append(variable).append(";\n");
        }
        if (type.equalsIgnoreCase("int")) {
          code.append(currentIndent).append("int ").append(variable).append(";\n");
        }
        
      }
      code.append("}");
      javaFileCreator.javaFileCreator(code.toString(), className + ".class", elementNode.get("package").asText());
    }
  }
}
