package it.tic.stz.geo.common;

import java.util.Arrays;

/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.common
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
public enum Geo {
    
    EPSG_4326("4326"),
    EPSG_5186("5186"),
    EPSG_5179("5179");
    

    private static final String PREFIX = "EPSG:";
    private final String code;
    private final String fullNm; 


    public String getCode() {
        return code;
    }
    
    public String getFullNm() {
        return fullNm;
    }

    Geo(String code) {
        this.code = code;
        this.fullNm = PREFIX + code;
    }
    
    public static String fromGeo(String code) {
        if(code.isBlank()) {
            throw new IllegalArgumentException("없는 좌표 입니다.");
        }
        String replaceCode = code.trim().toUpperCase().replace(PREFIX, "");
        
        return Arrays.stream(values())
                .filter(geo -> geo.code.equals(replaceCode))
                .findFirst()
                .toString();
    }
}
