package it.tic.stz.geo.common;

/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.common
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 8. 31.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * -
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/08/31 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
public enum BuildField {
    // dbf필드명, DB컬럼명
    A1("A1",  "buld_intgr_idnt_no"),   // GIS건물통합식별번호
    A2("A2",  "pnu"),                  // 고유번호
    A3("A3",  "stdg_cd"),              // 법정동코드
    A4("A4",  "stdg_nm"),              // 법정동명
    A5("A5",  "lotno"),                // 지번
    A6("A6",  "spcl_se_cd"),           // 특수지코드
    A7("A7",  "spcl_se_nm"),           // 특수지구분명
    A8("A8",  "buld_prpos_cd"),        // 건축물용도코드
    A9("A9",  "buld_prpos_nm"),        // 건축물용도명
    A10("A10", "buld_strct_cd"),       // 건축물구조코드
    A11("A11", "buld_strct_nm"),       // 건축물구조명
    A12("A12", "buld_area"),           // 건축물면적
    A13("A13", "use_aprv_ymd"),        // 사용승인일자
    A14("A14", "totar"),               // 연면적
    A15("A15", "plot_area"),           // 대지면적
    A16("A16", "hgt"),                 // 높이
    A17("A17", "bcvr_rt"),             // 건폐율
    A18("A18", "far_rt"),              // 용적율
    A19("A19", "buld_id"),             // 건축물ID
    A20("A20", "volt_buld_yn"),        // 위반건축물여부
    A21("A21", "ref_sys_key"),         // 참조체계연계키
    A22("A22", "data_crtr_ymd"),       // 데이터기준일자
    A23("A23", "src_ctpv_sgg_cd"),     // 원천시도시군구코드
    A24("A24", "buld_nm"),             // 건물명
    A25("A25", "buld_dong_nm"),        // 건물동명
    A26("A26", "grnd_flr_cnt"),        // 지상층_수
    A27("A27", "udgd_flr_cnt"),        // 지하층_수
    A28("A28", "data_crt_chg_ymd");    // 데이터생성변경일자

    final String dbfNm;
    final String colNm;

    BuildField(String dbfNm, String colNm) {
        this.dbfNm = dbfNm;
        this.colNm = colNm;
    }
}
