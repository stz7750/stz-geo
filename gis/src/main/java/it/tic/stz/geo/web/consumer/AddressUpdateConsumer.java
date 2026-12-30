/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.web.consumer
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 11. 11.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * -
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/11/11 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
package it.tic.stz.geo.web.consumer;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class AddressUpdateConsumer {

    @CacheEvict(
        value = "getAddr",
        allEntries = true
    )
    @KafkaListener(topics = "rm-addr-cache", groupId = "address-cache-group")
    public void removeAddrCache(String executionId) {
        log.info("주소 캐시 삭제 이벤트 수신: executionId={}", executionId);
    }

}
