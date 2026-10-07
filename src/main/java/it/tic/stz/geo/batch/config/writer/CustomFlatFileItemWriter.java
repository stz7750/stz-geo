/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.batch.config.writer
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 10. 2.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * -
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/10/02 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
package it.tic.stz.geo.batch.config.writer;


import it.tic.stz.geo.common.util.StzMap;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import it.tic.stz.geo.common.FlatFileType;
import it.tic.stz.geo.common.sql.SqlBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.util.List;

@Configuration
@RequiredArgsConstructor
public class CustomFlatFileItemWriter {
    
    private final static String SIDO_FILE_KEY = "sidoKey";
    private final DataSource dataSource;
    
    @Bean(SIDO_FILE_KEY)
    @StepScope
    public JdbcBatchItemWriter<StzMap> sidoItemWriter(@Value("#{jobParameters['fileType']}") String fileType) {
        String sql  = switchSql(fileType);
        return new JdbcBatchItemWriterBuilder<StzMap>()
                .dataSource(dataSource)
                .sql(sql)
                .itemSqlParameterSourceProvider(item -> new MapSqlParameterSource(item.convertToMap()))
                .assertUpdates(false)
                .build();
    }
    
    private String switchSql(String fileType) {
        FlatFileType type = FlatFileType.valueOf(fileType);
    
        return switch (type) {
            case SIDO -> SqlBuilder.insert("tb_sido")
                    .columns(List.of("sido_cd", "sido_nm", "use_yn"))
                    .values(List.of(":sidoCd", ":sidoNm", ":useYn"))
                    .suffix("ON CONFLICT DO NOTHING")
                    .build();
    
            case ROAD_CODE -> SqlBuilder.insert("public.tb_road_code")
                    .columns(type.ToDbFieldNames())
                    .values(type.toDbFieldParamNames())
                    .suffix("ON CONFLICT DO NOTHING")
                    .build();

            case ADDRESS -> SqlBuilder.insert("public.tb_address")
                    .columns(type.ToDbFieldNames())
                    .values(type.toDbFieldParamNames())
                    .suffix("ON CONFLICT DO NOTHING")
                    .build();

            case ADDRESS_JIBUN -> SqlBuilder.insert("public.tb_address_jibun")
                    .columns(type.ToDbFieldNames())
                    .values(type.toDbFieldParamNames())
                    .suffix("ON CONFLICT DO NOTHING")
                    .build();

            case ADDRESS_DETAIL -> SqlBuilder.insert("public.tb_address_detail")
                    .columns(type.ToDbFieldNames())
                    .values(type.toDbFieldParamNames())
                    .suffix("ON CONFLICT DO NOTHING")
                    .build();
            default -> throw new IllegalArgumentException("지원하지 않는 유형");
        };
    }
}
