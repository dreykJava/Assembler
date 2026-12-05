import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SymbolTableTest {

    @Test
    void containsPredefinedSymbols() {
        SymbolTable table = new SymbolTable();

        assertEquals(0, table.getAddress("SP"));
        assertEquals(1, table.getAddress("LCL"));
        assertEquals(2, table.getAddress("ARG"));
        assertEquals(15, table.getAddress("R15"));
        assertEquals(16384, table.getAddress("SCREEN"));
        assertEquals(24576, table.getAddress("KBD"));
    }

    @Test
    void storesAndLooksUpNewSymbols() {
        SymbolTable table = new SymbolTable();

        assertFalse(table.contains("counter"));
        table.addEntry("counter", 16);

        assertTrue(table.contains("counter"));
        assertEquals(16, table.getAddress("counter"));
    }

    @Test
    void rejectsUnknownSymbols() {
        SymbolTable table = new SymbolTable();
        assertThrows(IllegalArgumentException.class,
                () -> table.getAddress("UNKNOWN"));
    }
}
