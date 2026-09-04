/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.web.controller
 * 👤 AUTHOR   : gimtaehun
 * 🕒 CREATED  : 26. 8. 30.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * -
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/08/30 | Author : gimtaehun | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
package it.tic.stz.geo.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequestMapping("/geo")
@Tag(name = "geo API", description = "좌표,주소 정보 확인")
public class GisController {
    
    
    
    @Operation(summary = "서버 상태 값 체크", description = "클라이언트 측에서 서버 상태 값을 확인하는 API")
    @GetMapping("status")
    public String getServerStatus() {
        return "Welcome My Service";
    }
}
