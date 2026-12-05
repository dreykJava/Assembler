import java.io.IOException;
import java.nio.file.Path;

public class Main {

    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            System.out.println("Usage: java Main <file.asm>");
            return;
        }

        Assembler assembler = new Assembler();
        Path outputPath = assembler.assemble(args[0]);

        System.out.println("Assembly completed: " + outputPath);
    }
}
