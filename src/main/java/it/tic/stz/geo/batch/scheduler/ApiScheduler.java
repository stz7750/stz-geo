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
import it.tic.stz.geo.common.util.StzMap;
import it.tic.stz.geo.web.mapper.RestaurantMapper;
import it.tic.stz.geo.web.service.RestaurantSyncService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

@Component
@RequiredArgsConstructor
public class ApiScheduler {
    private static final ZoneId ZONE = ZoneId.of("Asia/Seoul");
    private static final DateTimeFormatter FORMAT = DateTimeFormatter
            .ofPattern("uuuuMMddHHmmss").withResolverStyle(ResolverStyle.STRICT);

    private final RestaurantSyncService restaurantSyncService;
    private final RestaurantMapper restaurantMapper;

    @Scheduled(cron = "${data-go.scheduler.cron:0 0 0 * * MON}", zone = "Asia/Seoul")
    @BatchHistory(type = BatchHistoryType.SCHEDULER, value = "음식점 주간 동기화", targetTable = "general_restaurants")
    public void callApi() {
        StzMap history = restaurantMapper.getRestaurantHist();
        LocalDateTime from = history == null
                ? LocalDateTime.now(ZONE).minusWeeks(1).withNano(0)
                : LocalDateTime.parse(history.getString("returnedAt"), FORMAT);
        LocalDateTime before = from.plusWeeks(1);
        restaurantSyncService.sync(from.format(FORMAT), before.format(FORMAT), 100);
    }
}
