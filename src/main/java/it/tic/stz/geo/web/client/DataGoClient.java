package it.tic.stz.geo.web.client;

import it.tic.stz.geo.batch.domain.DataGo;
import it.tic.stz.geo.common.util.StzMap;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.web.client
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 10. 13.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * - 공공데이터 포털의 외식업체 상세 정보 API 호출
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/10/13 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
@FeignClient(name = "dataGoClient", url="${data-go.url}")
public interface DataGoClient {

    default StzMap getRestaurantsInfo(DataGo params) {
        return getRestaurantsInfo(params.toQueryMap());
    }

    @GetMapping(value = "/info", produces = "application/json")
    StzMap getRestaurantsInfo(@SpringQueryMap StzMap params);
}
