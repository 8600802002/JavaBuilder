package javacodemaker.service.main;

import com.fasterxml.jackson.databind.JsonNode;

import javacodemaker.filecreator.JavaFileCreator;

public class MainGenrator {
  private static final String INDENT = "    ";

  public void genrateMainFile(String elementName, JsonNode elementNode) {
    String applicationame = elementNode.get("appicationName").asText();
    StringBuilder code = new StringBuilder();
    JavaFileCreator javaFileCreator = new JavaFileCreator();
    code.append("package ").append(elementNode.get("package").asText()).append(";\n\n");
    // import org.springframework.boot.SpringApplication;
    // import org.springframework.boot.autoconfigure.SpringBootApplication;
    code.append("import org.springframework.boot.SpringApplication;\n");
    code.append("import org.springframework.boot.autoconfigure.SpringBootApplication;\n\n");
    genratingClassLevelAnnotatin(code);
    code.append("public class ").append(applicationame).append("{\n\n");
    int indentLevel = 0;
    genratingMainMethod(code, elementNode, applicationame, indentLevel + 1);
    code.append("}");
    javaFileCreator.javaFileCreator(code.toString(), applicationame+".class", elementNode.get("package").asText());
    
  }

  private void genratingClassLevelAnnotatin(StringBuilder code) {
    code.append("@SpringBootApplication\n");
  }

  private void genratingMainMethod(StringBuilder code, JsonNode elementNode, String applicationame, int indentLevel) {
    String currentIndent = INDENT.repeat(indentLevel);
    code.append(currentIndent).append("public static void main(String[] args){\n");
    code.append(currentIndent + currentIndent).append("SpringApplication.run(")
        .append(applicationame).append(".class, args);\n");
    code.append(currentIndent).append("}\n\n");
  }
}
