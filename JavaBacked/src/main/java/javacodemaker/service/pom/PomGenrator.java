package javacodemaker.service.pom;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;

import javacodemaker.filecreator.JavaFileCreator;
import javacodemaker.service.VariableReplacer;

public class PomGenrator {
  public void genratePOMFile(String elementName, JsonNode elementNode) throws IOException {
    VariableReplacer variableReplacer = new VariableReplacer();
    StringBuilder code = new StringBuilder();
    // for header declaration
    processingForHeaders(elementNode, code, elementName, variableReplacer);
    // for depandancies declaratin
    processingForDependencies(elementNode, code);
    // for plugins declaration
    // for plugin repository declaration
    processingForRepository(code);
    code.append("</project>");
    
    JavaFileCreator JavaFileCreator = new JavaFileCreator();
    JavaFileCreator.javaFileCreator(code.toString(), "pom.xml", "");
  }

  private void processingForRepository(StringBuilder code) throws IOException {
    String content = Files
        .readString(Paths.get("D:\\javacodemaker\\javacodemaker\\src\\main\\resources\\pomresources\\pomrepositories.txt"));
    code.append(content).append("\n");
    
  }

  private void processingForDependencies(JsonNode elementNode, StringBuilder code) {
    code.append("<dependencies>");
    JsonNode dependencyNode = elementNode.get("dependencies");
    if (dependencyNode.isArray()) {
      for (JsonNode dependency : dependencyNode) {
        code.append("<dependency>");
        code.append("<groupId>");
        code.append(dependency.get("groupId"));
        code.append("</groupId>");
        code.append("<artifactId>");
        code.append(dependency.get("artifactId"));
        code.append("</artifactId>");
        if (dependency.get("version").asText() != "") {
          code.append("<version>");
          code.append(dependency.get("version"));
          code.append("</version>");
        }
        code.append("</dependency>");
      }
    }
    code.append("</dependencies>");
  }

  private void processingForHeaders(JsonNode elementNode, StringBuilder code, String elementName,
      VariableReplacer variableReplacer) throws IOException {
    String content = Files
        .readString(Paths.get("D:\\javacodemaker\\javacodemaker\\src\\main\\resources\\pomresources\\pomheaders.txt"));
    Map<String, String> variables = new HashMap<>();
    variables.put("springboot", elementNode.get("springboot").asText());
    variables.put("groupId", elementNode.get("groupId").asText());
    variables.put("artifactId", elementNode.get("artifactId").asText());
    variables.put("description", elementNode.get("description").asText());
    variables.put("javaVersion", elementNode.get("groupId").asText());
    String pomheader = variableReplacer.replaceVariablesInFile(content, variables);
    code.append(pomheader).append("\n");
  }
}
