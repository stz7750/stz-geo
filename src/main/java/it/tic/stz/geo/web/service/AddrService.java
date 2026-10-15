/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.web.service
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 10. 15.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * -
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/10/15 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
package it.tic.stz.geo.web.service;

import it.tic.stz.geo.common.util.StzMap;
import it.tic.stz.geo.web.exception.ApiException;
import it.tic.stz.geo.web.exception.ExceptionMessage;
import it.tic.stz.geo.web.mapper.AddrMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddrService {
    
    private final AddrMapper addrMapper;
    @Cacheable(unless = "#result == null", value = "getAddr" , key = "#search + ':' + #page + ':' + #size", 
            condition = "#search != null && !#search.isBlank() && #page >= 1 && #size >= 1")
    public List<StzMap> getAddr(String search, int page, int size) {
        if (search == null || search.isBlank()) throw new ApiException(ExceptionMessage.INVALID_PARAMETER, "검색어를 입력해주세요.");
        if (page < 1 || size < 1) throw new ApiException(ExceptionMessage.INVALID_PARAMETER, "page와 size는 1 이상이어야 합니다.");

        long offset = (long) (page - 1) * size;
        return addrMapper.selectAddr(search.replaceAll("\\s+", ""), size, offset);
    }
}
