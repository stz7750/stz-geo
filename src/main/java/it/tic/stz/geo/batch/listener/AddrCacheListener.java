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

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.annotation.AfterJob;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Component;


@Component
public class AddrCacheListener {
    
    @AfterJob
    @CacheEvict(
        value = "getAddr",
        allEntries = true,
        condition = "#p0.status.name() == 'COMPLETED'"
    )
    public void removeAddrCache(JobExecution jobExecution) {
        /* 변동분 적재 시 캐시 삭제 */
    }
}
