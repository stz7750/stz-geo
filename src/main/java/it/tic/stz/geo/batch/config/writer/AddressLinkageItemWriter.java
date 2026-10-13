package it.tic.stz.geo.batch.config.writer;

import it.tic.stz.geo.common.AddressLinkageType;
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
import java.util.stream.Collectors;

@Configuration("addressLinkageWriterConfig")
@RequiredArgsConstructor
public class AddressLinkageItemWriter {

    private final DataSource dataSource;

    @Bean
    @StepScope
    public JdbcBatchItemWriter<StzMap> addressLinkageItemWriter(@Value("#{stepExecutionContext['sourceType']}") String sourceType) {
        if (sourceType == null || sourceType.isBlank()) throw new IllegalArgumentException("수신 파일의 sourceType이 필요합니다.");
        AddressLinkageType type = AddressLinkageType.valueOf(sourceType);
        return new JdbcBatchItemWriterBuilder<StzMap>()
                .dataSource(dataSource)
                .sql(switchSql(type))
                .itemSqlParameterSourceProvider(item -> {
                    MapSqlParameterSource parameters = new MapSqlParameterSource();
                    for (String column : type.getColumns()) {
                        String key = "geom".equals(column) ? "geomWkt" : StzMap.normalizeKey(column);
                        if (!item.containsKey(key)) throw new IllegalArgumentException("수신 파일에 필수 컬럼이 없습니다: " + key);
                        Object value = item.get(key);
                        if (type.getKeys().contains(column) && (value == null || value.toString().isBlank())) throw new IllegalArgumentException("수신 파일의 식별키가 비어 있습니다: " + column);
                        parameters.addValue(key, value);
                    }
                    return parameters;
                })
                .build();
    }

    private String switchSql(AddressLinkageType type) {
        var values = type.getColumns().stream().map(column -> "geom".equals(column) ? "ST_GeomFromText(:geomWkt, 5179)" : ":" + StzMap.normalizeKey(column)).toList();
        String updates = type.getColumns().stream().filter(column -> !type.getKeys().contains(column)).map(column -> column + " = EXCLUDED." + column).collect(Collectors.joining(", "));
        return SqlBuilder.insert("public." + type.getTableName()).columns(type.getColumns()).values(values).suffix("ON CONFLICT (" + String.join(", ", type.getKeys()) + ") DO UPDATE SET " + updates).build();
    }
}
