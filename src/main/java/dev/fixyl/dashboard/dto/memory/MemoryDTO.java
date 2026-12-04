package dev.fixyl.dashboard.dto.memory;

import org.jspecify.annotations.Nullable;

public record MemoryDTO(
    @Nullable Long totalMemory,
    @Nullable Long freeMemory,
    @Nullable Long availableMemory,
    @Nullable Long totalSwap,
    @Nullable Long freeSwap
) {}
