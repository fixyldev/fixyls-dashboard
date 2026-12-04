package dev.fixyl.dashboard.service.provider;

import java.util.Optional;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import dev.fixyl.dashboard.file.MemInfoFile;
import dev.fixyl.dashboard.util.ParseUtils;

@Component
public class MemoryProvider {

    private static final Pattern MEM_STRING_PATTERN = Pattern.compile("^\\d+\\skB$");

    private final MemInfoFile memInfoFile;

    public MemoryProvider(final MemInfoFile memInfoFile) {
        this.memInfoFile = memInfoFile;
    }

    public Optional<Long> getTotalMemory() {
        return memInfoFile.getMemTotal().flatMap(this::parseMemory);
    }

    public Optional<Long> getFreeMemory() {
        return memInfoFile.getMemFree().flatMap(this::parseMemory);
    }

    public Optional<Long> getAvailableMemory() {
        return memInfoFile.getMemAvailable().flatMap(this::parseMemory);
    }

    public Optional<Long> getTotalSwap() {
        return memInfoFile.getSwapTotal().flatMap(this::parseMemory);
    }

    public Optional<Long> getFreeSwap() {
        return memInfoFile.getSwapFree().flatMap(this::parseMemory);
    }

    private Optional<Long> parseMemory(final String memoryString) {
        if (!MEM_STRING_PATTERN.matcher(memoryString).matches()) {
            // Memory value was incorrectly formatted for some reason
            return Optional.empty();
        }

        return ParseUtils.parseLongOrEmpty(
            memoryString.substring(0, memoryString.length() - 3)
        ).map(memInKiB -> memInKiB * 1024);
    }

}
