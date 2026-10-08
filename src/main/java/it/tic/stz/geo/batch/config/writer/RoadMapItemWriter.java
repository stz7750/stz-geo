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
        if (sourceType == null || sourceType.isBlank()) {
            throw new IllegalArgumentException("파티션의 sourceType이 필요합니다.");
        }
        ShpType type = ShpType.valueOf(sourceType);
        List<String> columns = switch (type) {
            case TL_KODIS_BAS -> List.of(
                    "bas_ar", "bas_id", "bas_mgt_sn", "ctp_kor_nm",
                    "mvmn_de", "mvmn_resn", "ntfc_de", "opert_de",
                    "sig_cd", "sig_kor_nm", "geom"
            );
            case TL_SCCO_CTPRVN -> List.of(
                    "ctprvn_cd", "ctp_eng_nm", "ctp_kor_nm", "geom"
            );
            case TL_SCCO_EMD -> List.of(
                    "emd_cd", "emd_eng_nm", "emd_kor_nm", "geom"
            );
            case TL_SCCO_LI -> List.of(
                    "li_cd", "li_eng_nm", "li_kor_nm", "geom"
            );
            case TL_SCCO_SIG -> List.of(
                    "sig_cd", "sig_eng_nm", "sig_kor_nm", "geom"
            );
            case TL_SPBD_BULD -> List.of(
                    "bdtyp_cd", "bd_mgt_sn", "bsi_int_sn", "bsi_zon_no",
                    "buld_mnnm", "buld_nm", "buld_nm_dc", "buld_se_cd",
                    "buld_slno", "bul_dpn_se", "bul_eng_nm", "bul_man_no",
                    "emd_cd", "eqb_man_sn", "gro_flo_co", "li_cd",
                    "lnbr_mnnm", "lnbr_slno", "mntn_yn", "mvmn_de",
                    "mvmn_resn", "mvm_res_cd", "ntfc_de", "opert_de",
                    "pos_bul_nm", "rds_man_no", "rds_sig_cd", "rn_cd",
                    "sig_cd", "und_flo_co", "geom"
            );
            case TL_SPBD_ENTRC -> List.of(
                    "bul_man_no", "entrc_se", "ent_man_no", "eqb_man_sn",
                    "opert_de", "sig_cd", "geom"
            );
            case TL_SPBD_EQB -> List.of(
                    "eqb_man_sn", "opert_de", "sig_cd", "geom"
            );
            case TL_SPRD_INTRVL -> List.of(
                    "bsi_int_sn", "eve_bsi_mn", "eve_bsi_sl", "odd_bsi_mn",
                    "odd_bsi_sl", "opert_de", "rds_man_no", "sig_cd",
                    "geom"
            );
            case TL_SPRD_MANAGE -> List.of(
                    "alwnc_de", "alwnc_resn", "bsi_int", "eng_rn",
                    "mvmn_de", "mvmn_resn", "mvm_res_cd", "ntfc_de",
                    "opert_de", "rbp_cn", "rds_dpn_se", "rds_man_no",
                    "rep_cn", "rn", "rn_cd", "road_bt",
                    "road_lt", "roa_cls_se", "sig_cd", "wdr_rd_cd",
                    "geom"
            );
            case TL_SPRD_RW -> List.of(
                    "opert_de", "rw_sn", "sig_cd", "geom"
            );
        };

        List<String> values = columns.stream()
                .map(column -> "geom".equals(column)
                        ? "ST_GeomFromText(:geomWkt, 5179)"
                        : ":" + StzMap.normalizeKey(column))
                .toList();

        return SqlBuilder.insert("public." + type.getName())
                .columns(columns)
                .values(values)
                .suffix("ON CONFLICT DO NOTHING")
                .build();
    }
}
