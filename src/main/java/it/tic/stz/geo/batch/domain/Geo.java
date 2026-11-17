package it.tic.stz.geo.batch.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.batch.domain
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
public record Geo(
        BigDecimal srcGeomId,
        String buldIntgrIdntNo,
        String pnu,
        String stdgCd,
        String stdgNm,
        String lotno,
        String spclSeCd,
        String spclSeNm,
        String buldPrposCd,
        String buldPrposNm,
        String buldStrctCd,
        String buldStrctNm,
        BigDecimal buldArea,
        LocalDate useAprvYmd,
        BigDecimal totar,
        BigDecimal plotArea,
        BigDecimal hgt,
        BigDecimal bcvrRt,
        BigDecimal farRt,
        String buldId,
        String voltBuldYn,
        String refSysKey,
        LocalDate dataCrtrYmd,
        String srcCtpvSggCd,
        String buldNm,
        String buldDongNm,
        BigDecimal grndFlrCnt,
        BigDecimal udgdFlrCnt,
        LocalDate dataCrtChgYmd,
        String geomWkt,
        LocalDateTime regDt,
        LocalDateTime mdfcnDt
) {
}
