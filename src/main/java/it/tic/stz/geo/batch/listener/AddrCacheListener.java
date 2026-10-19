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

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.annotation.AfterJob;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Component;


@Component
@Slf4j
public class AddrCacheListener {
    
    @AfterJob
    @CacheEvict(
        value = "getAddr",
        allEntries = true,
        condition = "#p0.status.name() == 'COMPLETED'"
    )
    public void removeAddrCache(JobExecution jobExecution) {
        /* 변동분 적재 시 캐시 삭제 */
        log.info("주소자료 적재 배치 종료: executionId={}, status={}, startTime={}, endTime={}",
                jobExecution.getId(),
                jobExecution.getStatus(),
                jobExecution.getStartTime(),
                jobExecution.getEndTime());
    }
}
