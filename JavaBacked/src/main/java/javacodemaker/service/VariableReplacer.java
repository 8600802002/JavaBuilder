package javacodemaker.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class VariableReplacer {
  
  public String replaceVariablesInFile(String content, Map<String, String> variables) throws IOException {
    for (Map.Entry<String, String> entry : variables.entrySet()) {
      String placeholder = "${" + entry.getKey() + "}";
      String value = entry.getValue();
      content = content.replace(placeholder, value);
    }
    return content;
  }

  public String variableReplacer(String content, Map<String, String> variables) {
    String finalContent = null;
    try {
      finalContent = replaceVariablesInFile(content, variables);
    } catch (IOException e) {
      e.printStackTrace();
    }
    return finalContent;
  }
}
