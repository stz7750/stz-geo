package it.tic.stz.geo.common;

/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.common
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 10. 8.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * -
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/10/08 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */


public enum ShpType {

    TL_KODIS_BAS("tl_kodis_bas"),
    TL_SCCO_CTPRVN("tl_scco_ctprvn"),
    TL_SCCO_EMD("tl_scco_emd"),
    TL_SCCO_LI("tl_scco_li"),
    TL_SCCO_SIG("tl_scco_sig"),
    TL_SPBD_BULD("tl_spbd_buld"),
    TL_SPBD_ENTRC("tl_spbd_entrc"),
    TL_SPBD_EQB("tl_spbd_eqb"),
    TL_SPRD_INTRVL("tl_sprd_intrvl"),
    TL_SPRD_MANAGE("tl_sprd_manage"),
    TL_SPRD_RW("tl_sprd_rw");
    
    private final String name;
    
    
    ShpType(String name) {
        this.name = name;
    }
    
    public String getName() {
        return name;
    }
}
