package it.tic.stz.geo.common;

import java.util.List;

public enum AddressLinkageType {
    TI_SGCO_RNADR_MST("ti_sgco_rnadr_mst", List.of("adr_mng_no"), List.of("adr_mng_no", "sig_cd", "rn_cd", "buld_se_cd", "buld_mnnm", "buld_slno", "bul_man_no", "eqb_man_sn", "effect_de", "geom")),
    TI_SGCO_RNADR_DONG("ti_sgco_rnadr_dong", List.of("adr_mng_no", "bd_mgt_sn"), List.of("adr_mng_no", "sig_cd", "rn_cd", "buld_se_cd", "buld_mnnm", "buld_slno", "bul_man_no", "eqb_man_sn", "bd_mgt_sn", "geom")),
    TI_SPBD_ENTRC("ti_spbd_entrc", List.of("sig_cd", "ent_man_no"), List.of("bul_man_no", "entrc_se", "ent_man_no", "eqb_man_sn", "opert_de", "sig_cd", "geom")),
    TI_SPBD_ENTRC_DONG("ti_spbd_entrc_dong", List.of("sig_cd", "ent_man_no"), List.of("sig_cd", "ent_man_no", "bul_man_no", "entrc_se", "opert_de", "entrc_dc", "geom")),
    TI_SPOT_CNTC("ti_spot_cntc", List.of("sig_cd", "ent_man_no"), List.of("bsi_int_sn", "cnt_drc_ln", "cnt_dst_ln", "ent_man_no", "opert_de", "rds_man_no", "rds_sig_cd", "sig_cd", "geom")),
    TI_SCCO_CTPRVN("ti_scco_ctprvn", List.of("ctprvn_cd"), List.of("ctprvn_cd", "ctp_kor_nm", "ctp_eng_nm", "geom")),
    TI_SCCO_SIG("ti_scco_sig", List.of("sig_cd"), List.of("sig_cd", "sig_kor_nm", "sig_eng_nm", "geom")),
    TI_SCCO_EMD("ti_scco_emd", List.of("emd_cd"), List.of("emd_cd", "emd_kor_nm", "emd_eng_nm", "geom")),
    TI_SCCO_LI("ti_scco_li", List.of("li_cd"), List.of("li_cd", "li_kor_nm", "li_eng_nm", "geom")),
    TI_SCCO_GEMD("ti_scco_gemd", List.of("emd_cd"), List.of("emd_cd", "emd_kor_nm", "emd_eng_nm", "geom")),
    TI_KODIS_BAS("ti_kodis_bas", List.of("bas_mgt_sn"), List.of("bas_mgt_sn", "ctp_kor_nm", "sig_cd", "sig_kor_nm", "bas_id", "bas_ar", "ntfc_de", "mvmn_de", "mvmn_resn", "opert_de", "geom")),
    TI_SPPN_MAKAREA("ti_sppn_makarea", List.of("sig_cd", "makarea_id", "ntfc_yn"), List.of("sig_cd", "makarea_id", "ntfc_yn", "makarea_nm", "ntfc_de", "mvm_res_cd", "mvmn_resn", "opert_de", "makarea_ar", "mvmn_desc", "geom"));

    private final String tableName;
    private final List<String> keys;
    private final List<String> columns;

    AddressLinkageType(String tableName, List<String> keys, List<String> columns) {
        this.tableName = tableName;
        this.keys = keys;
        this.columns = columns;
    }

    public String getTableName() { return tableName; }
    public List<String> getKeys() { return keys; }
    public List<String> getColumns() { return columns; }
}
