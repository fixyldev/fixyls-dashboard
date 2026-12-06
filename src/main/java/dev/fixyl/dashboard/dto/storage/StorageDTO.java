package dev.fixyl.dashboard.dto.storage;

import org.jspecify.annotations.Nullable;

public record StorageDTO(
    String device,
    String mount,
    String filesystem,
    @Nullable VolumeCapacityDTO capacity
) {}
