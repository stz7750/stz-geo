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
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileUrlResource;

import java.net.MalformedURLException;

@Configuration
public class SidoFlatFileItemReader {


    @StepScope
    @Bean
    public FlatFileItemReader<StzMap> sidoFileItemReader(@Value("#{jobParameters['filePath']}") String filePath) throws MalformedURLException {
        return new FlatFileItemReaderBuilder<StzMap>()
                .name("flatfileReader")
                .resource(new FileUrlResource(filePath))
                .encoding("CP949")
                .linesToSkip(1)
                .saveState(true) // 재시작 시 위치 저장
                .delimited().delimiter("\t")
                .names("sidoCd", "sidoNm", "useYn")
                .fieldSetMapper(fieldSet -> {
                    String status = fieldSet.readString("useYn");

                    String useYn = switch (status) {
                        case "존재" -> "Y";
                        case "폐지" -> "N";
                        default -> throw new IllegalArgumentException(
                                "알 수 없는 폐지여부 값: " + status
                        );
                    };

                    StzMap item = new StzMap();
                    item.put("sidoCd", fieldSet.readString("sidoCd"));
                    item.put("sidoNm", fieldSet.readString("sidoNm"));
                    item.put("useYn", useYn);
                    return item;
                })
                .build();
    }
}
