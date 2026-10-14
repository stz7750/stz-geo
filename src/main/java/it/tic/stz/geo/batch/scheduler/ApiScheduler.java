/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.batch.scheduler
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 10. 13.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * -
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/10/13 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
package it.tic.stz.geo.batch.scheduler;


import it.tic.stz.geo.common.aspect.BatchHistory;
import it.tic.stz.geo.common.aspect.BatchHistoryType;
import it.tic.stz.geo.web.service.RestaurantSyncService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ApiScheduler {
    private final RestaurantSyncService restaurantSyncService;

    @Scheduled(cron = "${data-go.scheduler.cron:0 0 0 * * MON}", zone = "Asia/Seoul")
    @BatchHistory(type = BatchHistoryType.SCHEDULER, value = "음식점 주간 동기화", targetTable = "general_restaurants")
    public void callApi() {
        restaurantSyncService.importRestaurant();
    }
}
