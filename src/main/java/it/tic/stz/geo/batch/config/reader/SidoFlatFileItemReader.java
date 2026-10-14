/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.batch.config.reader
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
package it.tic.stz.geo.batch.config.reader;


import it.tic.stz.geo.common.util.StzMap;
import it.tic.stz.geo.common.FlatFileType;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileUrlResource;

import java.net.MalformedURLException;
import java.util.Locale;
import java.util.Objects;

@Configuration
public class SidoFlatFileItemReader {


    @StepScope
    @Bean
    public FlatFileItemReader<StzMap> sidoFileItemReader(@Value("#{stepExecutionContext['filePath'] ?: jobParameters['filePath']}") String filePath, @Value("#{stepExecutionContext['sourceType'] ?: jobParameters['type']}") String type) throws MalformedURLException {
        if (type == null || type.isBlank()) throw new IllegalArgumentException("TXT 자료 유형이 필요합니다.");
        FlatFileType fileType = FlatFileType.valueOf(type.trim().toUpperCase(Locale.ROOT));
        String[] fieldNames = fileType.fieldNames();
        return new FlatFileItemReaderBuilder<StzMap>()
                .name("flatfileReader")
                .resource(new FileUrlResource(filePath))
                .encoding(fileType.encoding())
                .comments("#", "No Data")
                .linesToSkip(fileType.linesToSkip())
                .saveState(true)
                .delimited().delimiter(fileType.delimiter())
                .quoteCharacter('\0')
                .names(fieldNames)
                .fieldSetMapper(fieldSet -> {
                    StzMap item = new StzMap();
                    for (String fieldName : fieldNames) item.put(fieldName, fieldSet.readString(fieldName));
                    if (fileType == FlatFileType.SIDO) {
                        String useYn = switch (Objects.requireNonNull(fieldSet.readString("useYn"))) {
                            case "존재" -> "Y";
                            case "폐지" -> "N";
                            default -> throw new IllegalArgumentException("알 수 없는 폐지여부 값: " + fieldSet.readString("useYn"));
                        };
                        item.put("useYn", useYn);
                    }
                    return item;
                })
                .build();
    }
}
