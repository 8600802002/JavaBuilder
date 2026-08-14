package javacodemaker.compilerchecker;


import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import java.io.File;

/**
 * A Java program that demonstrates how to compile a Java source file
 * and check for errors using the JavaCompiler API.
 */
public class CompilerChecker {

    public static void main(String[] args) {
        // Step 1: Get the system Java compiler.
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();

        if (compiler == null) {
            System.err.println("JavaCompiler is not available. Please ensure you are running this code with a JDK, not a JRE.");
            return;
        }

        // Step 2: Define the source file to compile.
        // This path is relative to the directory from which the program is run.
        File sourceFile = new File("D:\\javacodemaker\\javacodemaker\\src\\main\\java\\javacodemaker\\javacodemaker\\ProjectGeneratorService.java");

        if (!sourceFile.exists()) {
            System.err.println("Source file not found: " + sourceFile.getAbsolutePath());
            return;
        }

        System.out.println("Attempting to compile: " + sourceFile.getAbsolutePath());

        // Step 3: Run the compiler and get the result.
        // The 'run' method returns an exit code.
        int compilationResult = compiler.run(null, null, null, sourceFile.getPath());

        // Step 4: Check the result for errors.
        if (compilationResult == 0) {
            System.out.println("\nCompilation successful! No errors found.");
        } else {
            System.err.println("\nCompilation failed. Please check the compiler output above for details on the errors.");
        }
    }
}
