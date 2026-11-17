package it.tic.stz.geo.common;

import it.tic.stz.geo.common.util.CaseUtil;
import java.sql.Types;
import java.util.Locale;

public enum RestaurantField {
    OPN_ATMY_GRP_CD(Types.VARCHAR),
    MNG_NO(Types.VARCHAR),
    LCPMT_YMD(Types.VARCHAR),
    SALS_STTS_NM(Types.VARCHAR),
    CLSBIZ_YMD(Types.DATE),
    LCTN_AREA(Types.VARCHAR),
    LCTN_ZIP(Types.VARCHAR),
    ROAD_NM_ZIP(Types.VARCHAR),
    BPLC_NM(Types.VARCHAR),
    BZSTAT_SE_NM(Types.VARCHAR),
    DAT_UPDT_SE(Types.VARCHAR),
    BLDG_PSN_SE_NM(Types.VARCHAR),
    FCTRY_OFJB_EMP_CNT(Types.NUMERIC),
    FCTRY_PRODWK_EMP_CNT(Types.NUMERIC),
    FCTRY_SLSPOS_EMP_CNT(Types.NUMERIC),
    WTRSPPL_FCLT_SE_NM(Types.VARCHAR),
    ML_PRCTR_CNT(Types.NUMERIC),
    MLT_UTZTN_BSNSSP_YN(Types.VARCHAR),
    DAT_UPDT_PNT(Types.TIMESTAMP),
    ROAD_NM_ADDR(Types.VARCHAR),
    GRD_SE_NM(Types.VARCHAR),
    GRNAMT(Types.NUMERIC),
    HDOFC_EMP_CNT(Types.NUMERIC),
    DTL_SALS_STTS_NM(Types.VARCHAR),
    DTL_SALS_STTS_CD(Types.VARCHAR),
    FCLT_TOTAL_SCL(Types.NUMERIC),
    FML_PRCTR_CNT(Types.NUMERIC),
    SALS_STTS_CD(Types.VARCHAR),
    BIZPLC_SURRND_SE_NM(Types.VARCHAR),
    MRNT_AMOUNT(Types.NUMERIC),
    SNTTN_BZSTAT_NM(Types.VARCHAR),
    TRDTN_BSNSSP_PRINC_FD(Types.VARCHAR),
    TRDTN_BSNSSP_DSGN_NO(Types.VARCHAR),
    TELNO(Types.VARCHAR),
    CRD_INFO_X(Types.NUMERIC),
    CRD_INFO_Y(Types.NUMERIC),
    LOTNO_ADDR(Types.VARCHAR),
    HPG(Types.VARCHAR),
    LAST_MDFCN_PNT(Types.TIMESTAMP);
    private final int sqlType;

    RestaurantField(int sqlType) {
        this.sqlType = sqlType;
    }

    public int sqlType() {
        return sqlType;
    }

    public String columnName() {
        return name().toLowerCase(Locale.ROOT);
    }

    public String parameterName() {
        return CaseUtil.convert2CamelCase(columnName());
    }
}
