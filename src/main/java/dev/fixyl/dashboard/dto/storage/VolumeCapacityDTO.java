package dev.fixyl.dashboard.dto.storage;

public record VolumeCapacityDTO(
    long total,
    long unallocated,
    long usable
) {}
