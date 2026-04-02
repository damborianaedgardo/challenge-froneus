package com.froneus.dinosaur.adapter.in.scheduler;

import com.froneus.dinosaur.application.port.in.RefreshDinosaurStatusesUseCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.scheduler.enabled", havingValue = "true", matchIfMissing = true)
@Slf4j
public class DinosaurStatusScheduler {

    private final RefreshDinosaurStatusesUseCase refreshDinosaurStatusesUseCase;

    public DinosaurStatusScheduler(RefreshDinosaurStatusesUseCase refreshDinosaurStatusesUseCase) {
        this.refreshDinosaurStatusesUseCase = refreshDinosaurStatusesUseCase;
    }

    @Scheduled(cron = "${app.scheduler.cron}")
    public void updateStatuses() {
        log.info("Scheduler execution started");
        int updated = refreshDinosaurStatusesUseCase.refreshStatuses();
        log.info("Scheduler execution finished. updated={}", updated);
    }
}
