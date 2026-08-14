package javacodemaker.filecreator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

/**
 * A utility class to create a .java file at runtime.
 */
public class JavaFileCreator {
  public void javaFileCreator(String fileContent, String filename, String path) {
    String standard  = "D:/javacodemaker/output/";
    String finalpath = null ; 
    if(filename.equalsIgnoreCase("pom.xml")) {
      finalpath = standard + path;
    }else {
        finalpath = standard + "src/main/java/"+path;
    }
    System.out.print(finalpath);
    Path filePath = Paths.get(finalpath, filename);
    try {
      Path parentDir = filePath.getParent();
      if (parentDir != null) {
        Files.createDirectories(parentDir);
      }
      Files.writeString(filePath, fileContent, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
      System.out.println("Successfully created file: " + filePath.toAbsolutePath());
    } catch (IOException e) {
      // Handle any exceptions during file creation.
      System.err.println("Error creating the Java file: " + e.getMessage());
      e.printStackTrace();
    }
  }
}
