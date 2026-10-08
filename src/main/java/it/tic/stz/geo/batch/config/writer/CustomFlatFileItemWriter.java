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


import it.tic.stz.geo.batch.domain.Sido;
import it.tic.stz.geo.common.sql.SqlBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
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
    public ItemWriter<Sido> sidoItemWriter() {
        String sql  = SqlBuilder.insert("tb_sido")
                        .columns(List.of("sido_cd", "sido_nm", "use_yn"))
                        .values(List.of(":sidoCd", ":sidoNm", ":useYn"))
                        .build();
        return new JdbcBatchItemWriterBuilder<Sido>()
                .dataSource(dataSource)
                .sql(sql)
                .beanMapped()
                .assertUpdates(false)
                .build();
    }
}
