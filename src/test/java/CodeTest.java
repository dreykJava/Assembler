import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CodeTest {

    private final Code code = new Code();

    @Test
    void translatesDestinationMnemonics() {
        assertEquals("000", code.dest(null));
        assertEquals("001", code.dest("M"));
        assertEquals("010", code.dest("D"));
        assertEquals("111", code.dest("AMD"));
    }

    @Test
    void translatesComputationMnemonics() {
        assertEquals("0101010", code.comp("0"));
        assertEquals("0110000", code.comp("A"));
        assertEquals("0001100", code.comp("D"));
        assertEquals("1110000", code.comp("M"));
        assertEquals("0000010", code.comp("D+A"));
        assertEquals("1000010", code.comp("D+M"));
    }

    @Test
    void translatesJumpMnemonics() {
        assertEquals("000", code.jump(null));
        assertEquals("001", code.jump("JGT"));
        assertEquals("010", code.jump("JEQ"));
        assertEquals("111", code.jump("JMP"));
    }

    @Test
    void rejectsUnknownMnemonics() {
        assertThrows(IllegalArgumentException.class, () -> code.dest("X"));
        assertThrows(IllegalArgumentException.class, () -> code.comp("Q"));
        assertThrows(IllegalArgumentException.class, () -> code.jump("JXYZ"));
    }
}
