package it.tic.stz.geo.batch.config.writer;

import it.tic.stz.geo.common.AddressLinkageType;
import it.tic.stz.geo.common.sql.SqlBuilder;
import it.tic.stz.geo.common.util.CaseUtil;
import it.tic.stz.geo.common.util.StzMap;
import it.tic.stz.geo.batch.config.reader.GeoItemReader;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Configuration("addressLinkageWriterConfig")
@RequiredArgsConstructor
public class AddressLinkageItemWriter {

    private final DataSource dataSource;

    @Bean
    @StepScope
    public JdbcBatchItemWriter<StzMap> addressLinkageItemWriter(
            @Value("#{stepExecutionContext['sourceType']}") String sourceType,
            @Value("#{stepExecution}") StepExecution stepExecution) {
        AddressLinkageType type = AddressLinkageType.valueOf(sourceType);
        JdbcBatchItemWriter<StzMap> writer = new JdbcBatchItemWriter<>() {
            private boolean initialized;

            @Override
            public void afterPropertiesSet() {
                // Reader.open() 이후 첫 쓰기에서 SQL을 설정하고 초기화한다.
            }

            @Override
            public void write(Chunk<? extends StzMap> chunk) throws Exception {
                if (!initialized) {
                    List<?> fields = (List<?>) stepExecution.getExecutionContext().get(GeoItemReader.DBF_COLUMNS_KEY);
                    List<String> columns = new ArrayList<>();
                    for (Object field : fields) columns.add(CaseUtil.convert2SnakeCase(field.toString()));
                    columns.add("geom");
                    setSql(switchSql(type, columns));
                    super.afterPropertiesSet();
                    initialized = true;
                }
                super.write(chunk);
            }
        };
        writer.setDataSource(dataSource);
        writer.setItemSqlParameterSourceProvider(item -> new MapSqlParameterSource(item.convertToMap()));
        return writer;
    }

    private String switchSql(AddressLinkageType type, List<String> columns) {
        var values = columns.stream().map(column -> "geom".equals(column) ? "ST_GeomFromText(:geomWkt, 5179)" : ":" + StzMap.normalizeKey(column)).toList();
        String updates = columns.stream().filter(column -> !type.getKeys().contains(column))
                .map(column -> column + " = COALESCE(EXCLUDED." + column + ", " + type.getTableName() + "." + column + ")")
                .collect(Collectors.joining(", "));
        return SqlBuilder.insert("public." + type.getTableName()).columns(columns).values(values)
                .suffix("ON CONFLICT (" + String.join(", ", type.getKeys()) + ") DO UPDATE SET " + updates).build();
    }
}
