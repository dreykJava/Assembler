import java.io.IOException;
import java.nio.file.Path;

public class Main {

    public static void main(String[] args) throws IOException {
        Assembler assembler = new Assembler();
        Path outputPath = assembler.assemble("Add.asm");

        System.out.println("Assembly completed: " + outputPath);
    }
}
