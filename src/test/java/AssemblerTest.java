import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AssemblerTest {

    @TempDir
    Path tempDir;

    @Test
    void translatesAddProgramIntoExpectedHackCode() throws IOException {
        Path asmFile = tempDir.resolve("Add.asm");
        Files.writeString(asmFile, String.join("\n",
                "@2",
                "D=A",
                "@3",
                "D=D+A",
                "@0",
                "M=D",
                ""));

        Path output = new Assembler().assemble(asmFile.toString());

        assertEquals(tempDir.resolve("Add.hack"), output);
        assertTrue(Files.exists(output));
        assertEquals(List.of(
                "0000000000000010",
                "1110110000010000",
                "0000000000000011",
                "1110000010010000",
                "0000000000000000",
                "1110001100001000"
        ), Files.readAllLines(output));
    }

    @Test
    void resolvesLabelsAndAllocatesVariablesStartingAtAddress16() throws IOException {
        Path asmFile = tempDir.resolve("Symbols.asm");
        Files.writeString(asmFile, String.join("\n",
                "@counter",
                "M=1",
                "(LOOP)",
                "@LOOP",
                "0;JMP",
                "@counter",
                "D=M",
                ""));

        Path output = new Assembler().assemble(asmFile.toString());

        assertEquals(List.of(
                "0000000000010000", // counter is assigned RAM address 16
                "1110111111001000", // M=1
                "0000000000000010", // LOOP is ROM address 2
                "1110101010000111", // 0;JMP
                "0000000000010000", // counter reuses address 16
                "1111110000010000"  // D=M
        ), Files.readAllLines(output));
    }

    @Test
    void rejectsDuplicateLabels() throws IOException {
        Path asmFile = tempDir.resolve("Duplicate.asm");
        Files.writeString(asmFile, "(LOOP)\n(LOOP)\n");

        assertThrows(IllegalArgumentException.class,
                () -> new Assembler().assemble(asmFile.toString()));
    }

    @Test
    void rejectsInvalidComputationMnemonic() throws IOException {
        Path asmFile = tempDir.resolve("Invalid.asm");
        Files.writeString(asmFile, "D=Q\n");

        assertThrows(IllegalArgumentException.class,
                () -> new Assembler().assemble(asmFile.toString()));
    }

    @Test
    void reportsMissingInputFile() {
        Path missingFile = tempDir.resolve("missing.asm");

        assertThrows(IOException.class,
                () -> new Assembler().assemble(missingFile.toString()));
    }
}
