package it.tic.stz.geo.common;

import java.util.List;

public enum AddressLinkageType {
    TI_SGCO_RNADR_MST("ti_sgco_rnadr_mst", List.of("adr_mng_no"), List.of("adr_mng_no", "sig_cd", "rn_cd", "buld_se_cd", "buld_mnnm", "buld_slno", "bul_man_no", "eqb_man_sn", "effect_de", "geom")),
    TI_SPBD_ENTRC("ti_spbd_entrc", List.of("sig_cd", "ent_man_no"), List.of("bul_man_no", "entrc_se", "ent_man_no", "eqb_man_sn", "opert_de", "sig_cd", "geom")),
    TI_SPOT_CNTC("ti_spot_cntc", List.of("sig_cd", "ent_man_no"), List.of("bsi_int_sn", "cnt_drc_ln", "cnt_dst_ln", "ent_man_no", "opert_de", "rds_man_no", "rds_sig_cd", "sig_cd", "geom"));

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
