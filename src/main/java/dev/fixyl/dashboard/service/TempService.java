package dev.fixyl.dashboard.service;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import dev.fixyl.dashboard.dto.temp.TempDTO;
import dev.fixyl.dashboard.service.provider.TempProvider;
import dev.fixyl.dashboard.sse.SseEmitterRegistry;

@Service
public class TempService {

    private static final long INTERVAL_MILLIS = 1000L;
    private static final String EVENT_NAME = "temp";

    private final AtomicBoolean isRunning = new AtomicBoolean(false);

    private final SseEmitterRegistry registry;
    private final TempProvider tempProvider;

    public TempService(SseEmitterRegistry registry, TempProvider tempProvider) {
        this.registry = registry;
        this.tempProvider = tempProvider;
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
        registry.broadcast(EVENT_NAME, buildTempDTOList());
    }

    private List<TempDTO> buildTempDTOList() {
        return tempProvider.getTemps().stream()
            .map(temp -> new TempDTO(
                temp.temp(),
                temp.name(),
                temp.label()
            )).toList();
    }

}
