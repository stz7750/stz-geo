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


import it.tic.stz.geo.common.sql.SqlBuilder;
import it.tic.stz.geo.common.RestaurantField;
import it.tic.stz.geo.common.util.StzMap;
import it.tic.stz.geo.common.util.CaseUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.util.List;
import java.util.stream.Collectors;

@Configuration
@RequiredArgsConstructor
public class CustomFlatFileItemWriter {

    private final static String COMMON_FILE_KEY = "FLAT_FILE_COMMON";
    private static final List<String> RESTAURANT_COLUMNS = java.util.Arrays.stream(RestaurantField.values())
            .map(RestaurantField::columnName).toList();
    private final DataSource dataSource;

    @Bean(COMMON_FILE_KEY)
    @StepScope
    public JdbcBatchItemWriter<StzMap> commonItemWriter(
            @Value("#{jobParameters['type']}") String type) {
        String sql  = switchSql(type);
        return new JdbcBatchItemWriterBuilder<StzMap>()
                .dataSource(dataSource)
                .sql(sql)
                .itemSqlParameterSourceProvider(item -> {
                    MapSqlParameterSource parameters = new MapSqlParameterSource(item.convertToMap());
                    if ("RESTAURANTS".equals(type)) {
                        for (RestaurantField field : RestaurantField.values()) {
                            parameters.registerSqlType(field.parameterName(), field.sqlType());
                        }
                    }
                    return parameters;
                })
                .assertUpdates(false)
                .build();
    }

    private String switchSql(String type) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("type은 필수입니다.");
        }
        String result = switch (type) {
            case "RESTAURANTS" -> restaurantSql();
            case "SIDO" -> SqlBuilder.insert("tb_sido")
                        .columns(List.of("sido_cd", "sido_nm", "use_yn"))
                        .values(List.of(":sidoCd", ":sidoNm", ":useYn"))
                        .build();
            default -> throw new IllegalArgumentException("지원하지 않는 type입니다: " + type);

        };
        return result;
    }

    private String restaurantSql() {
        String updates = RESTAURANT_COLUMNS.stream()
                .filter(column -> !column.equals("opn_atmy_grp_cd") && !column.equals("mng_no"))
                .map(column -> column + " = EXCLUDED." + column)
                .collect(Collectors.joining(",\n"));

        return SqlBuilder.insert("public.general_restaurants")
                .columns(RESTAURANT_COLUMNS)
                .values(RESTAURANT_COLUMNS.stream()
                        .map(column -> ":" + CaseUtil.convert2CamelCase(column))
                        .toList())
                .suffix("ON CONFLICT (opn_atmy_grp_cd, mng_no) DO UPDATE SET\n" + updates)
                .suffix("""
                        WHERE general_restaurants.dat_updt_pnt IS NULL
                           OR EXCLUDED.dat_updt_pnt >= general_restaurants.dat_updt_pnt
                        """)
                .build();
    }
}
