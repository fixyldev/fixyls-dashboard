package dev.fixyl.dashboard.service;

import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import dev.fixyl.dashboard.dto.memory.MemoryDTO;
import dev.fixyl.dashboard.service.provider.MemoryProvider;
import dev.fixyl.dashboard.sse.SseEmitterRegistry;

@Service
public class MemoryService {

    private static final long INTERVAL_MILLIS = 1000L;
    private static final String EVENT_NAME = "memory";

    private final AtomicBoolean isRunning = new AtomicBoolean(false);

    private final SseEmitterRegistry registry;
    private final MemoryProvider memoryProvider;

    public MemoryService(SseEmitterRegistry registry, MemoryProvider memoryProvider) {
        this.registry = registry;
        this.memoryProvider = memoryProvider;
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
        registry.broadcast(EVENT_NAME, buildMemoryDTO());
    }

    private MemoryDTO buildMemoryDTO() {
        return new MemoryDTO(
            memoryProvider.getTotalMemory().orElse(null),
            memoryProvider.getFreeMemory().orElse(null),
            memoryProvider.getAvailableMemory().orElse(null),
            memoryProvider.getTotalSwap().orElse(null),
            memoryProvider.getFreeSwap().orElse(null)
        );
    }

}
