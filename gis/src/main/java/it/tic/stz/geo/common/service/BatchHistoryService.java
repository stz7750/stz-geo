package it.tic.stz.geo.common.service;

import it.tic.stz.geo.common.aspect.BatchHistoryType;
import it.tic.stz.geo.common.entity.BatchHistoryEntity;
import it.tic.stz.geo.common.repository.BatchHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class BatchHistoryService {
    private final BatchHistoryRepository repository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordReturn(BatchHistoryType type, String historyName, String methodSignature, String targetTable) {
        repository.save(new BatchHistoryEntity(type, historyName, methodSignature, targetTable, Instant.now()));
    }
}
