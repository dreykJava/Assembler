import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ParserTest {

    @TempDir
    Path tempDir;

    @Test
    void removesCommentsWhitespaceAndEmptyLines() throws IOException {
        Path asmFile = tempDir.resolve("ParserInput.asm");
        Files.writeString(asmFile, String.join("\n",
                "// full-line comment",
                "   @ 1 2   // inline comment",
                "",
                " D = A ",
                " ( LOOP ) "
        ));

        Parser parser = new Parser(asmFile.toString());

        assertTrue(parser.hasMoreCommands());

        parser.advance();
        assertEquals("@12", parser.getCurrentCommand());
        assertEquals(CommandType.A_COMMAND, parser.commandType());
        assertEquals("12", parser.symbol());

        parser.advance();
        assertEquals("D=A", parser.getCurrentCommand());
        assertEquals(CommandType.C_COMMAND, parser.commandType());
        assertEquals("D", parser.dest());
        assertEquals("A", parser.comp());
        assertNull(parser.jump());

        parser.advance();
        assertEquals("(LOOP)", parser.getCurrentCommand());
        assertEquals(CommandType.L_COMMAND, parser.commandType());
        assertEquals("LOOP", parser.symbol());

        assertFalse(parser.hasMoreCommands());
    }

    @Test
    void splitsAllPartsOfCInstruction() throws IOException {
        Path asmFile = tempDir.resolve("CInstruction.asm");
        Files.writeString(asmFile, "D=M;JGT\n");

        Parser parser = new Parser(asmFile.toString());
        parser.advance();

        assertEquals("D", parser.dest());
        assertEquals("M", parser.comp());
        assertEquals("JGT", parser.jump());
    }
}
