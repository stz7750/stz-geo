package it.tic.stz.geo.common.repository;

import it.tic.stz.geo.common.entity.BatchHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BatchHistoryRepository extends JpaRepository<BatchHistoryEntity, Long> {
}
