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
import it.tic.stz.geo.common.FlatFileType;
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
import java.util.Arrays;
import java.util.stream.Collectors;

@Configuration
@RequiredArgsConstructor
public class CustomFlatFileItemWriter {

    private final static String COMMON_FILE_KEY = "FLAT_FILE_COMMON";
    private static final List<String> RESTAURANT_COLUMNS = Arrays.stream(RestaurantField.values())
            .map(RestaurantField::columnName).toList();
    private final DataSource dataSource;

    @Bean(COMMON_FILE_KEY)
    @StepScope
    public JdbcBatchItemWriter<StzMap> commonItemWriter(@Value("#{stepExecutionContext['sourceType'] ?: jobParameters['type']}") String type) {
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
                    if (!"SIDO".equals(type) && !"RESTAURANTS".equals(type)) {
                        FlatFileType fileType = FlatFileType.valueOf(type);
                        for (String field : fileType.fieldNames()) {
                            if (!item.containsKey(field)) throw new IllegalArgumentException("TXT 필수 컬럼이 없습니다: " + field);
                            String value = item.getString(field);
                            if (List.of("floorSn", "hoSn", "hoSuffixSn").contains(field) && value.isBlank()) value = "0";
                            if (fileType.keyFields().contains(field) && value.isBlank()) throw new IllegalArgumentException("TXT 식별키가 비어 있습니다: " + field);
                            parameters.addValue(field, item.get(field) == null ? null : value);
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
            default -> addressSql(FlatFileType.valueOf(type));

        };
        return result;
    }

    private String addressSql(FlatFileType type) {
        List<String> keys = type.keyFields().stream().map(CaseUtil::convert2SnakeCase).toList();
        List<String> columns = type.ToDbFieldNames();
        String updates = columns.stream().filter(column -> !keys.contains(column)).map(column -> column + " = COALESCE(EXCLUDED." + column + ", " + type.tableName() + "." + column + ")").collect(Collectors.joining(", "));
        return SqlBuilder.insert(type.tableName()).columns(columns).values(type.toDbFieldParamNames()).suffix("ON CONFLICT (" + String.join(", ", keys) + ") DO UPDATE SET " + updates).build();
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
