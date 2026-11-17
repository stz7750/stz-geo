package it.tic.stz.geo.common;

import it.tic.stz.geo.common.util.CaseUtil;

import java.util.List;
import java.util.Locale;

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
    )),
    TH_SGCO_RNADR_MST("CP949", "|", 0, List.of("adrMngNo", "bjdCd", "sidoName", "sigunguName", "emdName", "liName", "mntnYn", "lnbrMnnm", "lnbrSlno", "roadCode", "roadName", "buldSeCd", "buldMnnm", "buldSlno", "admCd", "admName", "postalCode", "previousRoadAddress", "effectDe", "apartmentYn", "changeReasonCode", "buildingName", "localBuildingName", "remark")),
    TH_SGCO_RNADR_LNBR("CP949", "|", 0, List.of("adrMngNo", "bjdCd", "sidoName", "sigunguName", "emdName", "liName", "mntnYn", "lnbrMnnm", "lnbrSlno", "roadCode", "buldSeCd", "buldMnnm", "buldSlno", "changeReasonCode")),
    TH_SGCO_ENADR_MST("CP949", "|", 0, List.of("adrMngNo", "bjdCd", "sidoNameEn", "sigunguNameEn", "emdNameEn", "liNameEn", "roadCode", "roadNameEn", "buldSeCd", "buldMnnm", "buldSlno", "postalCode", "mntnYn", "lnbrMnnm", "lnbrSlno", "effectDe", "changeReasonCode")),
    TH_RNSPBD_ADRDC("CP949", "|", 0, List.of("sigCd", "dongSn", "floorSn", "hoSn", "hoSuffixSn", "dongName", "floorName", "hoName", "hoSuffixName", "undergroundYn", "bdMgtSn", "bjdCd", "roadCode", "buldSeCd", "buldMnnm", "buldSlno", "adrMngNo", "changeReasonCode")),
    TH_RNSPBT_ADRDC("CP949", "|", 0, List.of("sigCd", "dongSn", "floorSn", "hoSn", "hoSuffixSn", "dongName", "floorName", "hoName", "hoSuffixName", "undergroundYn", "bdMgtSn", "bjdCd", "roadCode", "buldSeCd", "buldMnnm", "buldSlno", "adrMngNo", "changeReasonCode"));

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
            case ADDRESS -> "주소_*.txt";
            case ADDRESS_JIBUN -> "지번_*.txt";
            case ADDRESS_DETAIL -> "adrdc_*.txt";
            case TH_SGCO_RNADR_MST, TH_SGCO_RNADR_LNBR, TH_SGCO_ENADR_MST, TH_RNSPBD_ADRDC, TH_RNSPBT_ADRDC -> "*." + name() + ".TXT";
        };
    }

    public List<String> keyFields() {
        return switch (this) {
            case TH_SGCO_RNADR_MST, TH_SGCO_ENADR_MST -> List.of("adrMngNo", "roadCode", "buldSeCd", "buldMnnm", "buldSlno");
            case TH_SGCO_RNADR_LNBR -> List.of("adrMngNo", "bjdCd", "mntnYn", "lnbrMnnm", "lnbrSlno");
            case TH_RNSPBD_ADRDC, TH_RNSPBT_ADRDC -> List.of("sigCd", "dongSn", "floorSn", "hoSn", "hoSuffixSn");
            default -> throw new IllegalArgumentException("ADS TXT 저장을 지원하지 않는 타입입니다: " + this);
        };
    }

    public String tableName() {
        keyFields();
        return "public." + name().toLowerCase(Locale.ROOT);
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

