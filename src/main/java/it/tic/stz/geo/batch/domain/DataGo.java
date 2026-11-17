package it.tic.stz.geo.batch.domain;

import it.tic.stz.geo.common.util.StzMap;

/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.batch.domain
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 10. 13.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * -
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/10/13 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
public record DataGo(String serviceKey, int pageNo, int numOfRows, String returnType,
                     String updatedFrom, String updatedBefore) {

    public DataGo(String serviceKey, int pageNo, int numOfRows, String returnType) {
        this(serviceKey, pageNo, numOfRows, returnType, null, null);
    }

    public StzMap toQueryMap() {
        StzMap params = new StzMap(true);
        params.put("serviceKey", serviceKey);
        params.put("pageNo", pageNo);
        params.put("numOfRows", numOfRows);
        params.put("returnType", returnType);
        if (updatedFrom != null) {
            params.put("cond[DAT_UPDT_PNT::GTE]", updatedFrom);
        }
        if (updatedBefore != null) {
            params.put("cond[DAT_UPDT_PNT::LT]", updatedBefore);
        }
        return params;
    }
}
