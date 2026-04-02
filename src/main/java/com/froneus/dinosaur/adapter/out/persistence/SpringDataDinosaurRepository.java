package com.froneus.dinosaur.adapter.out.persistence;

import com.froneus.dinosaur.domain.model.DinosaurStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataDinosaurRepository extends JpaRepository<DinosaurJpaEntity, Long> {
    boolean existsByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
    List<DinosaurJpaEntity> findByStatusNot(DinosaurStatus status);
}
