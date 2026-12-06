package dev.fixyl.dashboard.service;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import dev.fixyl.dashboard.dto.storage.StorageDTO;
import dev.fixyl.dashboard.dto.storage.VolumeCapacityDTO;
import dev.fixyl.dashboard.file.MountsFile.Mount;
import dev.fixyl.dashboard.service.provider.StorageProvider;
import dev.fixyl.dashboard.service.provider.StorageProvider.FileStoreStats;
import dev.fixyl.dashboard.sse.SseEmitterRegistry;

@Service
public class StorageService {

    private static final long INTERVAL_MILLIS = 1000L;
    private static final String EVENT_NAME = "storage";

    private final AtomicBoolean isRunning = new AtomicBoolean(false);

    private final SseEmitterRegistry registry;
    private final StorageProvider storageProvider;

    public StorageService(final SseEmitterRegistry registry, final StorageProvider storageProvider) {
        this.registry = registry;
        this.storageProvider = storageProvider;
    }

    @Scheduled(fixedRate = INTERVAL_MILLIS)
    private void tick() {
        if (!isRunning.compareAndSet(false, true)) {
            return;
        }

        try {
            update();
        } finally {
            isRunning.lazySet(false);
        }
    }

    private void update() {
        registry.broadcast(EVENT_NAME, buildStorageDTOList());
    }

    private List<StorageDTO> buildStorageDTOList() {
        List<StorageDTO> storageDTOs = new ArrayList<>();
        List<Mount> mounts = storageProvider.getMounts();

        for (Mount mount : mounts) {
            storageDTOs.add(new StorageDTO(
                mount.device(),
                mount.path(),
                mount.fs(),
                storageProvider.getFileStoreStats(Paths.get(mount.path()))
                    .map(this::buildVolumeCapacityDTO)
                    .orElse(null)
            ));

        }

        return storageDTOs;
    }

    private VolumeCapacityDTO buildVolumeCapacityDTO(final FileStoreStats fileStoreStats) {
        return new VolumeCapacityDTO(
            fileStoreStats.totalSpace(),
            fileStoreStats.unallocatedSpace(),
            fileStoreStats.usableSpace()
        );
    }

}
