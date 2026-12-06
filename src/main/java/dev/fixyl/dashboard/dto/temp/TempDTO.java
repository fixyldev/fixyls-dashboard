package dev.fixyl.dashboard.dto.temp;

import org.jspecify.annotations.Nullable;

public record TempDTO(
    long temp,
    @Nullable String name,
    @Nullable String label
) {}
