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
                         buld_slno, bul_man_no, eqb_man_sn, bd_mgt_sn, bul_eng_nm, geom)
                    SELECT adr_mng_no, :sigCd, :rnCd, :buldSeCd, :buldMnnm,
                        :buldSlno, :bulManNo, :eqbManSn, :bdMgtSn, :bulEngNm, geom
                    FROM building WHERE :eqbManSn > 0
                    ON CONFLICT (adr_mng_no, bd_mgt_sn) DO UPDATE SET
                        sig_cd = EXCLUDED.sig_cd, rn_cd = EXCLUDED.rn_cd,
                        buld_se_cd = EXCLUDED.buld_se_cd, buld_mnnm = EXCLUDED.buld_mnnm,
                        buld_slno = EXCLUDED.buld_slno, bul_man_no = EXCLUDED.bul_man_no,
                        eqb_man_sn = EXCLUDED.eqb_man_sn, bul_eng_nm = EXCLUDED.bul_eng_nm, geom = EXCLUDED.geom
                )
                INSERT INTO public.ti_sgco_rnadr_mst
                    (adr_mng_no, sig_cd, rn_cd, buld_se_cd, buld_mnnm,
                     buld_slno, bul_man_no, eqb_man_sn, effect_de, bul_eng_nm, geom)
                SELECT adr_mng_no, :sigCd, :rnCd, :buldSeCd, :buldMnnm,
                    :buldSlno, CASE WHEN :eqbManSn > 0 THEN 0 ELSE :bulManNo END,
                    :eqbManSn, :ntfcDe, :bulEngNm, geom FROM building
                ON CONFLICT (adr_mng_no) DO UPDATE SET
                    sig_cd = EXCLUDED.sig_cd, rn_cd = EXCLUDED.rn_cd,
                    buld_se_cd = EXCLUDED.buld_se_cd, buld_mnnm = EXCLUDED.buld_mnnm,
                    buld_slno = EXCLUDED.buld_slno, bul_man_no = EXCLUDED.bul_man_no,
                    eqb_man_sn = EXCLUDED.eqb_man_sn, effect_de = EXCLUDED.effect_de,
                    bul_eng_nm = EXCLUDED.bul_eng_nm,
                    geom = EXCLUDED.geom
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
