/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.batch.config.writer
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 9. 14.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * -
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/09/14 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
package it.tic.stz.geo.batch.config.writer;

import it.tic.stz.geo.common.sql.SqlBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.util.List;
import java.util.Map;

@Configuration
@RequiredArgsConstructor
public class GeoItemWriter {
    
    private static final String GEO_ITEM_WRITER = "itemWriter";
    private final DataSource dataSource;
    
    
    @Bean(name = GEO_ITEM_WRITER)
    public JdbcBatchItemWriter<Map<String, Object>> geoItemWriter() {
        String sql = SqlBuilder.insert("TB_BULD_INTGR_INFO")
                .columns(List.of(
                        "SRC_GEOM_ID",
                        "BULD_INTGR_IDNT_NO",
                        "PNU",
                        "STDG_CD",
                        "STDG_NM",
                        "LOTNO",
                        "SPCL_SE_CD",
                        "SPCL_SE_NM",
                        "BULD_PRPOS_CD",
                        "BULD_PRPOS_NM",
                        "BULD_STRCT_CD",
                        "BULD_STRCT_NM",
                        "BULD_AREA",
                        "USE_APRV_YMD",
                        "TOTAR",
                        "PLOT_AREA",
                        "HGT",
                        "BCVR_RT",
                        "FAR_RT",
                        "BULD_ID",
                        "VOLT_BULD_YN",
                        "REF_SYS_KEY",
                        "DATA_CRTR_YMD",
                        "SRC_CTPV_SGG_CD",
                        "BULD_NM",
                        "BULD_DONG_NM",
                        "GRND_FLR_CNT",
                        "UDGD_FLR_CNT",
                        "DATA_CRT_CHG_YMD",
                        "GEOM"
                ))
                .values(List.of(
                        ":SRC_GEOM_ID",
                        ":BULD_INTGR_IDNT_NO",
                        ":PNU",
                        ":STDG_CD",
                        ":STDG_NM",
                        ":LOTNO",
                        ":SPCL_SE_CD",
                        ":SPCL_SE_NM",
                        ":BULD_PRPOS_CD",
                        ":BULD_PRPOS_NM",
                        ":BULD_STRCT_CD",
                        ":BULD_STRCT_NM",
                        ":BULD_AREA",
                        "CAST(:USE_APRV_YMD AS date)",
                        ":TOTAR",
                        ":PLOT_AREA",
                        ":HGT",
                        ":BCVR_RT",
                        ":FAR_RT",
                        ":BULD_ID",
                        ":VOLT_BULD_YN",
                        ":REF_SYS_KEY",
                        "CAST(:DATA_CRTR_YMD AS date)",
                        ":SRC_CTPV_SGG_CD",
                        ":BULD_NM",
                        ":BULD_DONG_NM",
                        ":GRND_FLR_CNT",
                        ":UDGD_FLR_CNT",
                        "CAST(:DATA_CRT_CHG_YMD AS date)",
                        "ST_Multi(ST_GeomFromText(:GEOM_WKT, 5186))"
                ))
                .suffix("on conflict do nothing")
                .build();
        
        return new JdbcBatchItemWriterBuilder<Map<String, Object>>()
                .dataSource(dataSource)
                .sql(sql)
                .assertUpdates(false)
                .build();
    }
    
}
