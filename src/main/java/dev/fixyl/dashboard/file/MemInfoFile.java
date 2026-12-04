package dev.fixyl.dashboard.file;

import static dev.fixyl.dashboard.constant.Paths.PROC_MEMINFO;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Component;

@Component
public class MemInfoFile extends CompositeFile<String> {

    private final Set<String> keys = Set.of(
        "MemTotal",
        "MemFree",
        "MemAvailable",
        "SwapTotal",
        "SwapFree"
    );

    private final Path memInfoFilePath;

    public MemInfoFile(final PathResolver pathResolver) {
        this.memInfoFilePath = pathResolver.resolve(PROC_MEMINFO);
    }

    public Optional<String> getMemTotal() {
        return getValue("MemTotal");
    }

    public Optional<String> getMemFree() {
        return getValue("MemFree");
    }

    public Optional<String> getMemAvailable() {
        return getValue("MemAvailable");
    }

    public Optional<String> getSwapTotal() {
        return getValue("SwapTotal");
    }

    public Optional<String> getSwapFree() {
        return getValue("SwapFree");
    }

    @Override
    protected Map<String, String> readFile() {
        Map<String, String> values = new HashMap<>();

        try (
            BufferedReader reader = Files.newBufferedReader(memInfoFilePath);
        ) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] splitLines = line.split(":", 2);
                String key = splitLines[0].strip();

                if (splitLines.length != 2 || !keys.contains(key)) {
                    continue;
                }

                String value = splitLines[1].strip();
                values.put(key, value);
            }
        } catch (IOException _) {
            return Map.of();
        }

        return values;
    }

}
