/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.web.service
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 10. 19.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * -
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/10/19 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
package it.tic.stz.geo.web.service;


import it.tic.stz.geo.common.util.StzMap;
import it.tic.stz.geo.web.mapper.DshBrdMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DshBrdService {
    
    private final DshBrdMapper mapper;
    
    public List<StzMap> getBtchHistList(String type, String status) {
        return mapper.selectBtchHistList(type, status);
    }
}
