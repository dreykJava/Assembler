import java.util.HashMap;
import java.util.Map;

public class SymbolTable {

    private final Map<String, Integer> table = new HashMap<>();

    public SymbolTable() {
        // Predefined symbols from the Hack platform.
        addEntry("SP", 0);
        addEntry("LCL", 1);
        addEntry("ARG", 2);
        addEntry("THIS", 3);
        addEntry("THAT", 4);

        for (int i = 0; i <= 15; i++) {
            addEntry("R" + i, i);
        }

        addEntry("SCREEN", 16384);
        addEntry("KBD", 24576);
    }

    public void addEntry(String symbol, int address) {
        table.put(symbol, address);
    }

    public boolean contains(String symbol) {
        return table.containsKey(symbol);
    }

    public int getAddress(String symbol) {
        Integer address = table.get(symbol);
        if (address == null) {
            throw new IllegalArgumentException("Unknown symbol: " + symbol);
        }
        return address;
    }
}
