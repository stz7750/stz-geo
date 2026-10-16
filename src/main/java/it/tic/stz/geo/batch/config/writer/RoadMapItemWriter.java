/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.batch.config.writer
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
package it.tic.stz.geo.batch.config.writer;

import it.tic.stz.geo.common.ShpType;
import it.tic.stz.geo.common.AddressLinkageType;
import java.util.stream.Collectors;
import it.tic.stz.geo.common.sql.SqlBuilder;
import it.tic.stz.geo.common.util.StzMap;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;

import javax.sql.DataSource;
import java.util.List;

@Configuration("roadMapWriterConfig")
@RequiredArgsConstructor
public class RoadMapItemWriter {
    
    private final DataSource dataSource;
    
    private static final String ROAD_MAP_ITEM_WRITER = "roadMapItemWriter";
    
    @Bean(ROAD_MAP_ITEM_WRITER)
    @StepScope
    public JdbcBatchItemWriter<StzMap> roadMapItemWriter(@Value("#{stepExecutionContext['sourceType']}") String sourceType) {
        return new JdbcBatchItemWriterBuilder<StzMap>()
                .sql(switchSql(sourceType))
                .dataSource(dataSource)
                .assertUpdates(false)
                .itemSqlParameterSourceProvider(item -> {
                    MapSqlParameterSource parameters =
                            new MapSqlParameterSource();

                    for (Object key : item.keySet()) {
                        parameters.addValue(
                                key.toString(),
                                item.get(key)
                        );
                    }

                    return parameters;
                })
                .build();
    }
    
    
    private String switchSql(String sourceType) {
        ShpType source = ShpType.valueOf(sourceType);
        if (source == ShpType.TL_SPBD_EQB) return """
                UPDATE public.ti_sgco_rnadr_mst
                SET geom = ST_GeomFromText(:geomWkt, 5179)
                WHERE sig_cd = :sigCd AND eqb_man_sn = :eqbManSn
                """;
        if (source == ShpType.TL_SPBD_BULD) return """
                WITH building AS (
                    SELECT :sigCd || :emdCd || :rnCd || :buldSeCd
                        || lpad(CAST(:buldMnnm AS text), 5, '0')
                        || lpad(CAST(:buldSlno AS text), 5, '0') AS adr_mng_no,
                        ST_GeomFromText(:geomWkt, 5179) AS geom
                ), dong AS (
                    INSERT INTO public.ti_sgco_rnadr_dong
                        (adr_mng_no, sig_cd, rn_cd, buld_se_cd, buld_mnnm,
                        buld_slno, bul_man_no, eqb_man_sn, bdtyp_cd, bd_mgt_sn,
                        bsi_int_sn, bsi_zon_no, buld_nm, buld_nm_dc, bul_dpn_se,
                        bul_eng_nm, emd_cd, gro_flo_co, li_cd, lnbr_mnnm,
                        lnbr_slno, mntn_yn, mvmn_de, mvmn_resn, mvm_res_cd,
                        ntfc_de, opert_de, pos_bul_nm, rds_man_no, rds_sig_cd,
                        und_flo_co, geom)
                    SELECT adr_mng_no, :sigCd, :rnCd, :buldSeCd, :buldMnnm,
                        :buldSlno, :bulManNo, :eqbManSn, :bdtypCd, :bdMgtSn,
                        :bsiIntSn, :bsiZonNo, :buldNm, :buldNmDc, :bulDpnSe,
                        :bulEngNm, :emdCd, :groFloCo, :liCd, :lnbrMnnm,
                        :lnbrSlno, :mntnYn, :mvmnDe, :mvmnResn, :mvmResCd,
                        :ntfcDe, :opertDe, :posBulNm, :rdsManNo, :rdsSigCd,
                        :undFloCo, geom
                    FROM building WHERE true
                    ON CONFLICT (adr_mng_no, bd_mgt_sn) DO UPDATE SET
                        sig_cd = EXCLUDED.sig_cd, rn_cd = EXCLUDED.rn_cd, buld_se_cd = EXCLUDED.buld_se_cd,
                        buld_mnnm = EXCLUDED.buld_mnnm, buld_slno = EXCLUDED.buld_slno, bul_man_no = EXCLUDED.bul_man_no,
                        eqb_man_sn = EXCLUDED.eqb_man_sn, bdtyp_cd = EXCLUDED.bdtyp_cd, bsi_int_sn = EXCLUDED.bsi_int_sn,
                        bsi_zon_no = EXCLUDED.bsi_zon_no, buld_nm = EXCLUDED.buld_nm, buld_nm_dc = EXCLUDED.buld_nm_dc,
                        bul_dpn_se = EXCLUDED.bul_dpn_se, bul_eng_nm = EXCLUDED.bul_eng_nm, emd_cd = EXCLUDED.emd_cd,
                        gro_flo_co = EXCLUDED.gro_flo_co, li_cd = EXCLUDED.li_cd, lnbr_mnnm = EXCLUDED.lnbr_mnnm,
                        lnbr_slno = EXCLUDED.lnbr_slno, mntn_yn = EXCLUDED.mntn_yn, mvmn_de = EXCLUDED.mvmn_de,
                        mvmn_resn = EXCLUDED.mvmn_resn, mvm_res_cd = EXCLUDED.mvm_res_cd, ntfc_de = EXCLUDED.ntfc_de,
                        opert_de = EXCLUDED.opert_de, pos_bul_nm = EXCLUDED.pos_bul_nm, rds_man_no = EXCLUDED.rds_man_no,
                        rds_sig_cd = EXCLUDED.rds_sig_cd, und_flo_co = EXCLUDED.und_flo_co, geom = EXCLUDED.geom
                )
                    INSERT INTO public.ti_sgco_rnadr_mst
                        (adr_mng_no, sig_cd, rn_cd, buld_se_cd, buld_mnnm,
                        buld_slno, bul_man_no, eqb_man_sn, bdtyp_cd, bd_mgt_sn,
                        bsi_int_sn, bsi_zon_no, buld_nm, buld_nm_dc, bul_dpn_se,
                        bul_eng_nm, emd_cd, gro_flo_co, li_cd, lnbr_mnnm,
                        lnbr_slno, mntn_yn, mvmn_de, mvmn_resn, mvm_res_cd,
                        ntfc_de, opert_de, pos_bul_nm, rds_man_no, rds_sig_cd,
                        und_flo_co, effect_de, geom)
                    SELECT adr_mng_no, :sigCd, :rnCd, :buldSeCd, :buldMnnm,
                        :buldSlno, CASE WHEN :eqbManSn > 0 THEN 0 ELSE :bulManNo END, :eqbManSn, :bdtypCd, :bdMgtSn,
                        :bsiIntSn, :bsiZonNo, :buldNm, :buldNmDc, :bulDpnSe,
                        :bulEngNm, :emdCd, :groFloCo, :liCd, :lnbrMnnm,
                        :lnbrSlno, :mntnYn, :mvmnDe, :mvmnResn, :mvmResCd,
                        :ntfcDe, :opertDe, :posBulNm, :rdsManNo, :rdsSigCd,
                        :undFloCo, :ntfcDe, geom
                    FROM building WHERE true
                    ON CONFLICT (adr_mng_no) DO UPDATE SET
                        sig_cd = EXCLUDED.sig_cd, rn_cd = EXCLUDED.rn_cd, buld_se_cd = EXCLUDED.buld_se_cd,
                        buld_mnnm = EXCLUDED.buld_mnnm, buld_slno = EXCLUDED.buld_slno, bul_man_no = EXCLUDED.bul_man_no,
                        eqb_man_sn = EXCLUDED.eqb_man_sn, bdtyp_cd = EXCLUDED.bdtyp_cd, bd_mgt_sn = EXCLUDED.bd_mgt_sn,
                        bsi_int_sn = EXCLUDED.bsi_int_sn, bsi_zon_no = EXCLUDED.bsi_zon_no, buld_nm = EXCLUDED.buld_nm,
                        buld_nm_dc = EXCLUDED.buld_nm_dc, bul_dpn_se = EXCLUDED.bul_dpn_se, bul_eng_nm = EXCLUDED.bul_eng_nm,
                        emd_cd = EXCLUDED.emd_cd, gro_flo_co = EXCLUDED.gro_flo_co, li_cd = EXCLUDED.li_cd,
                        lnbr_mnnm = EXCLUDED.lnbr_mnnm, lnbr_slno = EXCLUDED.lnbr_slno, mntn_yn = EXCLUDED.mntn_yn,
                        mvmn_de = EXCLUDED.mvmn_de, mvmn_resn = EXCLUDED.mvmn_resn, mvm_res_cd = EXCLUDED.mvm_res_cd,
                        ntfc_de = EXCLUDED.ntfc_de, opert_de = EXCLUDED.opert_de, pos_bul_nm = EXCLUDED.pos_bul_nm,
                        rds_man_no = EXCLUDED.rds_man_no, rds_sig_cd = EXCLUDED.rds_sig_cd, und_flo_co = EXCLUDED.und_flo_co,
                        effect_de = EXCLUDED.effect_de, geom = EXCLUDED.geom
                """;

        AddressLinkageType type = AddressLinkageType.valueOf(source.name().replaceFirst("TL_", "TI_"));
        List<String> values = type.getColumns().stream()
                .map(column -> "geom".equals(column) ? "ST_GeomFromText(:geomWkt, 5179)" : ":" + StzMap.normalizeKey(column))
                .toList();
        String updates = type.getColumns().stream().filter(column -> !type.getKeys().contains(column))
                .map(column -> column + " = EXCLUDED." + column).collect(Collectors.joining(", "));
        String sql = SqlBuilder.insert("public." + type.getTableName())
                .columns(type.getColumns()).values(values)
                .suffix("ON CONFLICT (" + String.join(", ", type.getKeys()) + ") DO UPDATE SET " + updates)
                .build();
        if (source != ShpType.TL_SPBD_ENTRC) return sql;
        return """
                WITH dong AS (
                    INSERT INTO public.ti_spbd_entrc_dong
                        (sig_cd, ent_man_no, bul_man_no, entrc_se, opert_de, geom)
                    SELECT :sigCd, :entManNo, :bulManNo, :entrcSe, :opertDe,
                        ST_GeomFromText(:geomWkt, 5179)
                    WHERE :eqbManSn > 0 AND :bulManNo > 0
                    ON CONFLICT (sig_cd, ent_man_no) DO UPDATE SET
                        bul_man_no = EXCLUDED.bul_man_no, entrc_se = EXCLUDED.entrc_se,
                        opert_de = EXCLUDED.opert_de, geom = EXCLUDED.geom
                )
                """ + sql;
    }
}
