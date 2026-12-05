import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Assembler {

    private final SymbolTable symbolTable = new SymbolTable();
    private final Code code = new Code();
    private int nextVariableAddress = 16;

    public Path assemble(String inputFileName) throws IOException {
        Path inputPath = Paths.get(inputFileName).toAbsolutePath();

        if (!Files.isRegularFile(inputPath)) {
            throw new IOException("Input file does not exist: " + inputPath);
        }

        Path outputPath = makeOutputPath(inputPath);

        // Pass 1: collect label declarations and their ROM addresses.
        firstPass(inputPath);

        // Pass 2: translate A- and C-instructions into 16-bit words.
        secondPass(inputPath, outputPath);

        return outputPath;
    }

    private void firstPass(Path inputPath) throws IOException {
        Parser parser = new Parser(inputPath.toString());
        int romAddress = 0;

        while (parser.hasMoreCommands()) {
            parser.advance();
            CommandType type = parser.commandType();

            if (type == CommandType.L_COMMAND) {
                String label = parser.symbol();
                validateSymbol(label);

                if (symbolTable.contains(label)) {
                    throw new IllegalArgumentException("Duplicate or reserved label: " + label);
                }

                symbolTable.addEntry(label, romAddress);
            } else {
                romAddress++;
                if (romAddress > 32768) {
                    throw new IllegalArgumentException("Program is larger than Hack ROM");
                }
            }
        }
    }

    private void secondPass(Path inputPath, Path outputPath) throws IOException {
        Parser parser = new Parser(inputPath.toString());

        try (BufferedWriter writer = Files.newBufferedWriter(
                outputPath, StandardCharsets.UTF_8)) {

            while (parser.hasMoreCommands()) {
                parser.advance();
                CommandType type = parser.commandType();

                if (type == CommandType.L_COMMAND) {
                    // Labels do not generate machine instructions.
                    continue;
                }

                String machineInstruction;

                if (type == CommandType.A_COMMAND) {
                    int address = resolveAddress(parser.symbol());
                    machineInstruction = "0" + toBinary(address, 15);
                } else {
                    machineInstruction = "111"
                            + code.comp(parser.comp())
                            + code.dest(parser.dest())
                            + code.jump(parser.jump());
                }

                writer.write(machineInstruction);
                writer.newLine();
            }
        }
    }

    private int resolveAddress(String symbol) {
        if (symbol.matches("[0-9]+")) {
            int address;
            try {
                address = Integer.parseInt(symbol);
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("Address is too large: " + symbol);
            }

            if (address < 0 || address > 32767) {
                throw new IllegalArgumentException("A-instruction address must be from 0 to 32767: " + symbol);
            }

            return address;
        }

        validateSymbol(symbol);

        if (!symbolTable.contains(symbol)) {
            if (nextVariableAddress > 32767) {
                throw new IllegalArgumentException("No free RAM addresses remain for variables");
            }

            symbolTable.addEntry(symbol, nextVariableAddress);
            nextVariableAddress++;
        }

        return symbolTable.getAddress(symbol);
    }

    private void validateSymbol(String symbol) {
        if (symbol == null || !symbol.matches("[A-Za-z_.$:][A-Za-z0-9_.$:]*")) {
            throw new IllegalArgumentException("Invalid Hack symbol: " + symbol);
        }
    }

    private String toBinary(int value, int bitCount) {
        String binary = Integer.toBinaryString(value);
        return String.format("%" + bitCount + "s", binary).replace(' ', '0');
    }

    private Path makeOutputPath(Path inputPath) {
        String fileName = inputPath.getFileName().toString();
        int extensionIndex = fileName.lastIndexOf('.');
        String baseName = (extensionIndex > 0)
                ? fileName.substring(0, extensionIndex)
                : fileName;

        return inputPath.resolveSibling(baseName + ".hack");
    }
}
