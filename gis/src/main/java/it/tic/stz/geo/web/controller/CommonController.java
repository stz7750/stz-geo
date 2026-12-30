/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.web.controller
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
package it.tic.stz.geo.web.controller;


import it.tic.stz.geo.common.util.StzMap;
import it.tic.stz.geo.web.service.DshBrdService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("common")
public class CommonController {
    
    private final DshBrdService dshBrdService;
    
    
    @GetMapping("btch")
    public List<StzMap> getBtchHistList(@RequestParam(required = false, name="type") String type, @RequestParam(required = false , name = "status") String status) {
        return dshBrdService.getBtchHistList(type, status);
    }
}
