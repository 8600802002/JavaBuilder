package javacodemaker;

import javacodemaker.filecreator.JavaFileCreator;
import javacodemaker.service.ProjectGeneratorService2;

public class Main {
  public static void main(String[] args) {
    ProjectGeneratorService2 generator = new ProjectGeneratorService2();
    JsonFileReader JsonFileReader = new JsonFileReader();
    JavaFileCreator JavaFileCreator = new JavaFileCreator();
    try {
      String jsonConfig = JsonFileReader.readJsonFile();
      String generatedCode = generator.generate(jsonConfig);
      System.out.println();
      System.out.println(generatedCode);
      System.out.println();
    } catch (Exception e) {
      System.err.println();
    }
  }
}

