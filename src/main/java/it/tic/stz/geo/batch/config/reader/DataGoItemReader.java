package it.tic.stz.geo.batch.config.reader;

import it.tic.stz.geo.batch.domain.DataGo;
import it.tic.stz.geo.common.util.StzMap;
import it.tic.stz.geo.web.client.DataGoClient;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.ItemStreamReader;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

public class DataGoItemReader implements ItemStreamReader<StzMap> {
    private static final String POSITION = "dataGoReader.position";
    private static final String TOTAL = "dataGoReader.total";
    private final DataGoClient client;
    private final String serviceKey;
    private final String updatedFrom;
    private final String updatedBefore;
    private final int pageSize;
    private List<?> items = List.of();
    private int index;
    private long position;
    private long total = -1;
    private boolean loaded;

    public DataGoItemReader(DataGoClient client, String serviceKey, String updatedFrom,
                            String updatedBefore, int pageSize) {
        if (serviceKey == null || serviceKey.isBlank()) {
            throw new IllegalArgumentException("data-go.apiKey는 필수입니다.");
        }
        if (pageSize < 1 || pageSize > 100) {
            throw new IllegalArgumentException("pageSize는 1~100이어야 합니다.");
        }
        this.client = client;
        this.serviceKey = serviceKey.contains("%")
                ? URLDecoder.decode(serviceKey, StandardCharsets.UTF_8) : serviceKey;
        this.updatedFrom = updatedFrom;
        this.updatedBefore = updatedBefore;
        this.pageSize = pageSize;
    }

    @Override
    public void open(ExecutionContext context) {
        position = context.getLong(POSITION, 0);
        total = context.getLong(TOTAL, -1);
        items = List.of();
        index = 0;
        loaded = false;
    }

    @Override
    public StzMap read() {
        if (!loaded || (index >= items.size() && position < total)) {
            fetchPage();
        }
        if (position >= total) {
            return null;
        }
        Object item = items.get(index++);
        if (!(item instanceof Map<?, ?> map)) {
            throw new IllegalStateException("음식점 API 항목 형식이 올바르지 않습니다.");
        }
        position++;
        return new StzMap(map);
    }

    private void fetchPage() {
        int page = Math.toIntExact(position / pageSize + 1);
        int offset = (int) (position % pageSize);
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
        long receivedTotal;
        try {
            receivedTotal = Long.parseLong(body.getString("totalCount"));
        } catch (NumberFormatException e) {
            throw new IllegalStateException("음식점 API totalCount가 올바르지 않습니다.");
        }
        if (receivedTotal < 0 || (total >= 0 && receivedTotal != total) || position > receivedTotal) {
            throw new IllegalStateException("조회 중 전체 건수가 변경되었거나 올바르지 않습니다. 같은 기간을 새 실행으로 재조회하세요.");
        }
        total = receivedTotal;
        StzMap envelope = body.getStzMap("items");
        Object raw = envelope == null ? null : envelope.get("item");
        items = raw instanceof List<?> list ? list
                : raw instanceof Map<?, ?> map ? List.of(map) : List.of();
        long pageStart = position - offset;
        long expected = Math.min(pageSize, Math.max(0, total - pageStart));
        if (items.size() != expected) {
            throw new IllegalStateException("음식점 API 페이지 건수가 일치하지 않습니다: page=" + page);
        }
        index = offset;
        loaded = true;
    }

    @Override
    public void update(ExecutionContext context) {
        context.putLong(POSITION, position);
        context.putLong(TOTAL, total);
    }

    @Override
    public void close() {
        items = List.of();
        loaded = false;
    }
}
