package it.tic.stz.geo.web.service;

import it.tic.stz.geo.batch.domain.DataGo;
import it.tic.stz.geo.common.aspect.BatchHistory;
import it.tic.stz.geo.common.aspect.BatchHistoryType;
import it.tic.stz.geo.common.util.RestaurantDataConverter;
import it.tic.stz.geo.common.util.StzMap;
import it.tic.stz.geo.web.client.DataGoClient;
import it.tic.stz.geo.web.mapper.RestaurantMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class RestaurantSyncService {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter
            .ofPattern("uuuuMMddHHmmss").withResolverStyle(ResolverStyle.STRICT);
    private final DataGoClient client;
    private final RestaurantMapper mapper;
    private final String serviceKey;
    
    private static final ZoneId ZONE = ZoneId.of("Asia/Seoul");

    public RestaurantSyncService(DataGoClient client, RestaurantMapper mapper,
                                 @Value("${data-go.apiKey}") String serviceKey) {
        this.client = client;
        this.mapper = mapper;
        this.serviceKey = serviceKey.contains("%")
                ? URLDecoder.decode(serviceKey, StandardCharsets.UTF_8) : serviceKey;
    }

    public static void validate(String from, String before, int pageSize) {
        if (pageSize < 1 || pageSize > 100) {
            throw new IllegalArgumentException("pageSize는 1~100이어야 합니다.");
        }
        try {
            if (from == null || before == null || !from.matches("\\d{14}") || !before.matches("\\d{14}")
                    || !LocalDateTime.parse(from, FORMAT).isBefore(LocalDateTime.parse(before, FORMAT))) {
                throw new IllegalArgumentException();
            }
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("조회 기간은 유효한 yyyyMMddHHmmss이며 시작이 종료보다 빨라야 합니다.");
        }
    }
    
    public int importRestaurant() {
        StzMap history = mapper.getRestaurantHist();
        LocalDateTime from = history == null
                ? LocalDateTime.now(ZONE).minusWeeks(1).withNano(0)
                : LocalDateTime.parse(history.getString("returnedAt"), FORMAT);
        LocalDateTime before = from.plusWeeks(1);
        StzMap result = sync(from.format(FORMAT), before.format(FORMAT), 100);
        return Math.toIntExact(result.getLong("totalCount"));
    }

    @BatchHistory(type = BatchHistoryType.API, value = "음식점 변동 데이터 동기화", targetTable = "general_restaurants")
    public StzMap sync(String updatedFrom, String updatedBefore, int pageSize) {
        validate(updatedFrom, updatedBefore, pageSize);
        long total = -1;
        long readCount = 0;
        long affectedCount = 0;
        int page = 1;
        while (true) {
            StzMap result;
            try {
                result = client.getRestaurantsInfo(
                        new DataGo(serviceKey, page, pageSize, "JSON", updatedFrom, updatedBefore));
            } catch (RuntimeException e) {
                throw new IllegalStateException("음식점 API 호출 실패: page=" + page
                        + ", error=" + e.getClass().getSimpleName());
            }
            StzMap response = result == null ? null : result.getStzMap("response");
            StzMap header = response == null ? null : response.getStzMap("header");
            if (header == null || !List.of("0", "00").contains(header.getString("resultCode"))) {
                throw new IllegalStateException("음식점 API 응답 실패: page=" + page);
            }
            StzMap body = response.getStzMap("body");
            if (body == null) {
                throw new IllegalStateException("음식점 API body가 없습니다.");
            }
            long currentTotal;
            try {
                currentTotal = Long.parseLong(body.getString("totalCount"));
            } catch (NumberFormatException e) {
                throw new IllegalStateException("음식점 API totalCount가 올바르지 않습니다.");
            }
            if (currentTotal < 0 || (total >= 0 && total != currentTotal)) {
                throw new IllegalStateException("조회 중 전체 건수가 변경되었거나 올바르지 않습니다. 같은 기간을 다시 조회하세요.");
            }
            total = currentTotal;
            StzMap envelope = body.getStzMap("items");
            Object raw = envelope == null ? null : envelope.get("item");
            List<?> items = raw instanceof List<?> list ? list
                    : raw instanceof Map<?, ?> map ? List.of(map) : List.of();
            long expected = Math.min(pageSize, total - readCount);
            if (items.size() != expected) {
                throw new IllegalStateException("음식점 API 페이지 건수가 일치하지 않습니다: page=" + page);
            }
            List<StzMap> converted = new ArrayList<>(items.size());
            for (Object item : items) {
                if (!(item instanceof Map<?, ?> map)) {
                    throw new IllegalStateException("음식점 API 항목 형식이 올바르지 않습니다.");
                }
                converted.add(RestaurantDataConverter.convert(new StzMap(map)));
            }
            if (!converted.isEmpty()) {
                affectedCount += mapper.mergeRestaurants(converted);
            }
            readCount += items.size();
            if (readCount >= total) {
                break;
            }
            page = Math.incrementExact(page);
        }
        StzMap summary = new StzMap();
        summary.put("status", "COMPLETED");
        summary.put("updatedFrom", updatedFrom);
        summary.put("updatedBefore", updatedBefore);
        summary.put("totalCount", total);
        summary.put("readCount", readCount);
        summary.put("affectedCount", affectedCount);
        summary.put("pageCount", page);
        return summary;
    }
}
