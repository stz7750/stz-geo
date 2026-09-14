/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.batch.config.processor
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 9. 14.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * -
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/09/14 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
package it.tic.stz.geo.batch.config.processor;

import it.tic.stz.geo.batch.domain.Geo;
import org.jspecify.annotations.Nullable;
import org.springframework.batch.infrastructure.item.ItemProcessor;

import java.util.LinkedHashMap;
import java.util.Map;

public class GeoItemProcessor implements ItemProcessor<Map<String, Object>, Map<String, Object>> {
    @Override
    public @Nullable Map<String, Object> process(Map<String, Object> item) throws Exception {
        Map<String, Object> result = new LinkedHashMap<>();

        item.forEach((key, value) -> {
            String dbColumnName = toDbColumnName(key);
            result.put(dbColumnName, normalizeValue(dbColumnName, value));
        });

        return result;
    }
    
    private Object normalizeValue(String dbColumnName, Object value) {
        if (!isDateColumn(dbColumnName)) {
            return value;
        }
        
        if (value instanceof String text && text.isBlank()) {
            return null;
        }
        
        return value;
    }
    
    private boolean isDateColumn(String dbColumnName) {
        return "USE_APRV_YMD".equals(dbColumnName)
                || "DATA_CRTR_YMD".equals(dbColumnName)
                || "DATA_CRT_CHG_YMD".equals(dbColumnName);
    }
    
    private String toDbColumnName(String key) {
        return switch (key.toUpperCase()) {
            case "A0" -> "SRC_GEOM_ID";
            case "A1" -> "BULD_INTGR_IDNT_NO";
            case "A2" -> "PNU";
            case "A3" -> "STDG_CD";
            case "A4" -> "STDG_NM";
            case "A5" -> "LOTNO";
            case "A6" -> "SPCL_SE_CD";
            case "A7" -> "SPCL_SE_NM";
            case "A8" -> "BULD_PRPOS_CD";
            case "A9" -> "BULD_PRPOS_NM";
            case "A10" -> "BULD_STRCT_CD";
            case "A11" -> "BULD_STRCT_NM";
            case "A12" -> "BULD_AREA";
            case "A13" -> "USE_APRV_YMD";
            case "A14" -> "TOTAR";
            case "A15" -> "PLOT_AREA";
            case "A16" -> "HGT";
            case "A17" -> "BCVR_RT";
            case "A18" -> "FAR_RT";
            case "A19" -> "BULD_ID";
            case "A20" -> "VOLT_BULD_YN";
            case "A21" -> "REF_SYS_KEY";
            case "A22" -> "DATA_CRTR_YMD";
            case "A23" -> "SRC_CTPV_SGG_CD";
            case "A24" -> "BULD_NM";
            case "A25" -> "BULD_DONG_NM";
            case "A26" -> "GRND_FLR_CNT";
            case "A27" -> "UDGD_FLR_CNT";
            case "A28" -> "DATA_CRT_CHG_YMD";
            default -> key.toUpperCase();
        };
    }
}
