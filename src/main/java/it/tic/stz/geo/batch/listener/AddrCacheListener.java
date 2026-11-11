/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.batch.listener
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 10. 16.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * -
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/10/16 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
package it.tic.stz.geo.batch.listener;

import it.tic.stz.geo.common.util.StzMap;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.annotation.AfterJob;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
@Slf4j
public class AddrCacheListener {
    
    private final KafkaTemplate<String, String> kafkaTemplate;
    
    /*@AfterJob
    @CacheEvict(
        value = "getAddr",
        allEntries = true,
        condition = "#p0.status.name() == 'COMPLETED'"
    )
    public void removeAddrCache(JobExecution jobExecution) {
        *//* 변동분 적재 시 캐시 삭제 *//*
        log.info("주소자료 적재 배치 종료: executionId={}, status={}, startTime={}, endTime={}",
                jobExecution.getId(),
                jobExecution.getStatus(),
                jobExecution.getStartTime(),
                jobExecution.getEndTime());
    }*/
    
    
    @AfterJob
    public void afterJob(JobExecution jobExecution) {
        if (jobExecution.getStatus() != BatchStatus.COMPLETED) return;
    
        kafkaTemplate.send(
            "rm-addr-cache",
            String.valueOf(jobExecution.getId())
        ).whenComplete((result, exception) -> {
            if (exception != null) {
                // 발행 실패 기록 및 재처리
                // DLQ 처리 예정
            }
        });
    }
}
