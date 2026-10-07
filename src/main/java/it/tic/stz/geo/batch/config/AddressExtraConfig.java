package it.tic.stz.geo.batch.config;

import it.tic.stz.geo.batch.history.BatchHistoryListener;
import it.tic.stz.geo.batch.config.reader.FlatFileResources;
import it.tic.stz.geo.batch.config.reader.StableMultiResourceItemReader;
import it.tic.stz.geo.common.FlatFileType;
import it.tic.stz.geo.common.util.StzMap;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.infrastructure.item.file.MultiResourceItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.io.IOException;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.Comparator;

@Configuration
@RequiredArgsConstructor
public class AddressExtraConfig {
    private final JobRepository jobRepository;
    private final PlatformTransactionManager tx;

    @Bean
    public Step addressExtraStep(
            @Qualifier("addressExtraReader") MultiResourceItemReader<StzMap> reader,
            @Qualifier("addressExtraWriter") JdbcBatchItemWriter<StzMap> writer, BatchHistoryListener history) {
        return new StepBuilder("addressExtraStep", jobRepository)
                .<StzMap, StzMap>chunk(3000)
                .transactionManager(tx).reader(reader).writer(writer).listener(history).build();
    }

    public static Resource[] extraResources(String filePath, String directoryPath) throws IOException {
        if (filePath != null && !filePath.isBlank()) {
            Path address = Path.of(filePath).toAbsolutePath().normalize();
            String name = Normalizer.normalize(address.getFileName().toString(), Normalizer.Form.NFC);
            if (!name.startsWith("주소_") || !name.endsWith(".txt")) {
                throw new IllegalArgumentException("ADDRESS 단일 파일은 주소_*.txt 이름이어야 합니다.");
            }
            return FlatFileResources.resolve(null, address.getParent().toString(),
                    "부가정보_" + name.substring("주소_".length()), FlatFileType.ADDRESS);
        }
        return FlatFileResources.resolve(null, directoryPath, "부가정보_*.txt", FlatFileType.ADDRESS);
    }

    @Bean
    @StepScope
    public MultiResourceItemReader<StzMap> addressExtraReader(
            @Value("#{jobParameters['filePath']}") String filePath,
            @Value("#{jobParameters['directoryPath']}") String directoryPath) throws IOException {
        var resources = extraResources(filePath, directoryPath);
        String[] names = {"addressId", "administrativeDongCode", "administrativeDongName",
                "postalCode", "postalSequence", "deliveryName", "registerBuildingName",
                "localBuildingName", "isApartment"};
        var delegate = new FlatFileItemReaderBuilder<StzMap>()
                .name("addressExtraDelegate").encoding("CP949").saveState(true)
                .delimited().delimiter("|").names(names)
                .fieldSetMapper(fields -> {
                    StzMap item = new StzMap();
                    for (String name : names) {
                        String value = fields.readString(name);
                        item.put(name, value.isEmpty() ? null : value);
                    }
                    if (fields.readString("addressId").isEmpty()) {
                        throw new IllegalArgumentException("부가정보 addressId는 필수입니다.");
                    }
                    item.put("isApartment", switch (fields.readString("isApartment")) {
                        case "0" -> false;
                        case "1" -> true;
                        case "" -> null;
                        default -> throw new IllegalArgumentException("잘못된 isApartment 값");
                    });
                    return item;
                }).build();
        var reader = new StableMultiResourceItemReader<StzMap>(resources, delegate);
        reader.setName("addressExtraReader");
        reader.setResources(resources);
        reader.setComparator(Comparator.comparing(Resource::getDescription));
        reader.setStrict(true);
        reader.setSaveState(true);
        return reader;
    }

    @Bean
    public JdbcBatchItemWriter<StzMap> addressExtraWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<StzMap>()
                .dataSource(dataSource)
                .sql("""
                        UPDATE public.tb_address
                           SET administrative_dong_code = :administrativeDongCode,
                               administrative_dong_name = :administrativeDongName,
                               register_building_name = :registerBuildingName,
                               local_building_name = :localBuildingName,
                               is_apartment = :isApartment,
                               updated_at = CURRENT_TIMESTAMP
                         WHERE address_id = :addressId
                           AND ROW(administrative_dong_code, administrative_dong_name,
                                   register_building_name, local_building_name, is_apartment)
                               IS DISTINCT FROM
                               ROW(CAST(:administrativeDongCode AS text), CAST(:administrativeDongName AS text),
                                   CAST(:registerBuildingName AS text), CAST(:localBuildingName AS text),
                                   CAST(:isApartment AS boolean))
                        """)
                .itemSqlParameterSourceProvider(item -> new MapSqlParameterSource(item.convertToMap()))
                .assertUpdates(false).build();
    }
}
