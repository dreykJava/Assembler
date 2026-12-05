import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class Parser {

    private final List<String> commands = new ArrayList<>();
    private int currentIndex = -1;
    private String currentCommand;

    public Parser(String fileName) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(
                Paths.get(fileName), StandardCharsets.UTF_8)) {

            String line;
            while ((line = reader.readLine()) != null) {
                int commentIndex = line.indexOf("//");
                if (commentIndex != -1) {
                    line = line.substring(0, commentIndex);
                }

                // In Hack assembly, whitespace is insignificant.
                line = line.replaceAll("\\s+", "");

                if (!line.isEmpty()) {
                    commands.add(line);
                }
            }
        }
    }

    public boolean hasMoreCommands() {
        return currentIndex + 1 < commands.size();
    }

    public void advance() {
        if (!hasMoreCommands()) {
            throw new NoSuchElementException("There are no more commands");
        }

        currentIndex++;
        currentCommand = commands.get(currentIndex);
    }

    public CommandType commandType() {
        ensureCurrentCommand();

        if (currentCommand.startsWith("@")) {
            return CommandType.A_COMMAND;
        }

        if (currentCommand.startsWith("(") && currentCommand.endsWith(")")) {
            return CommandType.L_COMMAND;
        }

        return CommandType.C_COMMAND;
    }

    public String symbol() {
        ensureCurrentCommand();

        if (commandType() == CommandType.A_COMMAND) {
            return currentCommand.substring(1);
        }

        if (commandType() == CommandType.L_COMMAND) {
            return currentCommand.substring(1, currentCommand.length() - 1);
        }

        return null;
    }

    public String dest() {
        ensureCurrentCommand();

        int equalsIndex = currentCommand.indexOf('=');
        if (equalsIndex == -1) {
            return null;
        }

        return currentCommand.substring(0, equalsIndex);
    }

    public String comp() {
        ensureCurrentCommand();

        int equalsIndex = currentCommand.indexOf('=');
        int semicolonIndex = currentCommand.indexOf(';');

        int start = (equalsIndex == -1) ? 0 : equalsIndex + 1;
        int end = (semicolonIndex == -1) ? currentCommand.length() : semicolonIndex;

        return currentCommand.substring(start, end);
    }

    public String jump() {
        ensureCurrentCommand();

        int semicolonIndex = currentCommand.indexOf(';');
        if (semicolonIndex == -1) {
            return null;
        }

        return currentCommand.substring(semicolonIndex + 1);
    }

    // Kept as a convenient helper for debugging and testing.
    public String getCurrentCommand() {
        ensureCurrentCommand();
        return currentCommand;
    }

    private void ensureCurrentCommand() {
        if (currentCommand == null) {
            throw new IllegalStateException("Call advance() before reading the current command");
        }
    }
}
