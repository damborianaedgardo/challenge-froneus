package com.froneus.dinosaur.application.service;

import com.froneus.dinosaur.application.port.in.RefreshDinosaurStatusesUseCase;
import com.froneus.dinosaur.application.port.out.DinosaurRepositoryPort;
import com.froneus.dinosaur.application.port.out.StatusChangePublisherPort;
import com.froneus.dinosaur.domain.model.Dinosaur;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
@Slf4j
public class DinosaurStatusRefreshService implements RefreshDinosaurStatusesUseCase {

    private final DinosaurRepositoryPort dinosaurRepository;
    private final StatusChangePublisherPort statusChangePublisher;

    public DinosaurStatusRefreshService(DinosaurRepositoryPort dinosaurRepository,
                                        StatusChangePublisherPort statusChangePublisher) {
        this.dinosaurRepository = dinosaurRepository;
        this.statusChangePublisher = statusChangePublisher;
    }

    @Override
    public int refreshStatuses() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endangeredThreshold = now.plusHours(24);

        List<Dinosaur> dinosaurs = dinosaurRepository.findAllNotExtinct();
        log.info("Starting dinosaur status refresh. candidates={}", dinosaurs.size());
        int updated = 0;

        for (Dinosaur dinosaur : dinosaurs) {
            boolean changed = false;

            if (dinosaur.getExtinctionDate().isBefore(now)) {
                changed = dinosaur.markExtinct();
            } else if (dinosaur.getExtinctionDate().isBefore(endangeredThreshold)) {
                changed = dinosaur.markEndangered();
            }

            if (changed) {
                dinosaurRepository.save(dinosaur);
                statusChangePublisher.publish(dinosaur.getId(), dinosaur.getStatus(), now);
                log.info("Dinosaur status changed. id={} newStatus={}", dinosaur.getId(), dinosaur.getStatus());
                updated++;
            }
        }

        log.info("Dinosaur status refresh completed. updated={}", updated);
        return updated;
    }
}
