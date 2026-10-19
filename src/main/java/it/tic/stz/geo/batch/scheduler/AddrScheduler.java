/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.batch.scheduler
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
package it.tic.stz.geo.batch.scheduler;


import it.tic.stz.geo.common.aspect.BatchHistory;
import it.tic.stz.geo.common.aspect.BatchHistoryType;
import it.tic.stz.geo.web.service.AddressLinkageService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AddrScheduler {
    
    private final AddressLinkageService addressLinkageService;

    // 로컬 테스트: 매일 오전 10시 43분 24초 (테스트 후 오전 6시로 복구)
    @Scheduled(
        cron = "${address.linkage.scheduler.cron:24 43 10 * * *}",
        zone = "Asia/Seoul"
    )
    @BatchHistory(type = BatchHistoryType.SCHEDULER, value = "주소 변동분 다운로드 및 적재 요청")
    public void syncAddress() {
        addressLinkageService.download(null, null);
    } 
}
