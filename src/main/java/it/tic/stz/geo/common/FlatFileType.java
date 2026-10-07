package it.tic.stz.geo.common;

import it.tic.stz.geo.common.util.CaseUtil;

import java.util.List;

/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.common
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 10. 7.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * -
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/10/07 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
public enum FlatFileType {
    SIDO("CP949", "\t", 1, List.of(
            "sidoCd", "sidoNm", "useYn"
    )),
    ROAD_CODE("CP949", "|", 0, List.of(
            "roadCode", "roadNameKo", "roadNameEn", "emdSeq",
            "sidoNameKo", "sidoNameEn", "sigunguNameKo", "sigunguNameEn",
            "emdNameKo", "emdNameEn", "emdType", "emdCode", "useCode",
            "changeReasonCode", "changeHistory", "announcedDate", "abolishedDate"
    )),
    ADDRESS("CP949", "|", 0, List.of(
            "addressId", "roadCode", "emdSeq", "levelCode",
            "buildingMainNo", "buildingSubNo", "postalCode",
            "changeReasonCode", "announcedDate", "previousRoadAddress",
            "hasAssignedDetail"
    )),
    ADDRESS_JIBUN("CP949", "|", 0, List.of(
            "addressId", "jibunSeq", "legalDongCode",
            "sidoNameKo", "sigunguNameKo", "legalEmdNameKo", "legalRiNameKo",
            "isMountain", "mainNo", "subNo", "isPrimary"
    )),
    ADDRESS_DETAIL("CP949", "|", 0, List.of(
            "sigunguCode", "dongSeq", "floorSeq", "hoSeq", "suffixSeq",
            "dongName", "floorName", "hoName", "hoSuffix", "isUnderground",
            "buildingManagementNo", "legalDongCode", "roadCode", "levelCode",
            "buildingMainNo", "buildingSubNo"
    ));

    private final String encoding;
    private final String delimiter;
    private final int linesToSkip;
    private final List<String> fieldList;

    FlatFileType(String encoding, String delimiter, int linesToSkip, List<String> fieldList) {
        this.encoding = encoding;
        this.delimiter = delimiter;
        this.linesToSkip = linesToSkip;
        this.fieldList = List.copyOf(fieldList);
    }

    public String filePattern() {
        return switch (this) {
            case SIDO -> "*.txt";
            case ROAD_CODE -> "개선_도로명코드_*.txt";
            case ADDRESS -> "주소_*.txt";
            case ADDRESS_JIBUN -> "지번_*.txt";
            case ADDRESS_DETAIL -> "adrdc_*.txt";
        };
    }

    public String encoding() {
        return encoding;
    }

    public String delimiter() {
        return delimiter;
    }

    public int linesToSkip() {
        return linesToSkip;
    }

    public String[] fieldNames() {
        return fieldList.toArray(String[]::new);
    }
    
    public List<String> ToDbFieldNames() {
        return fieldList.stream().map(CaseUtil::convert2SnakeCase).toList();
    }
    
    public List<String> toDbFieldParamNames() {
        return fieldList.stream()
                .map(":%s"::formatted)
                .toList();
    }
}
