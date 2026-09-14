/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.batch.config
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
package it.tic.stz.geo.batch.config;


import it.tic.stz.geo.batch.config.processor.GeoItemProcessor;
import it.tic.stz.geo.batch.config.reader.GeoItemReader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.Map;


@Configuration
@RequiredArgsConstructor
@Slf4j
public class GeoConfig {
    
    private final JobRepository jobRepository;
    private final PlatformTransactionManager tx;
    
    private static final String GEO_JOB = "geoJob";
    private static final String GEO_STEP = "geoStep";
    
    @Bean(name = GEO_JOB)
    public Job geoJob(Step geoStep) {
        return new JobBuilder(GEO_JOB, jobRepository)
                .start(geoStep)
                .build();
    } 
    
    @Bean(name = GEO_STEP)
    public Step geoStep(GeoItemReader geoItemReader, @Qualifier("itemWriter")JdbcBatchItemWriter<Map<String, Object>> itemWriter) {
        return new StepBuilder(GEO_STEP, jobRepository)
                .<Map<String, Object> , Map<String, Object>>chunk(3000)
                .transactionManager(tx)
                .reader(geoItemReader)
                .processor(new GeoItemProcessor())
                .writer(itemWriter)
                .build();
    }
    
    @Bean
    @StepScope
    public GeoItemReader geoItemReader(@Value("#{jobParameters['filePath']}") String filePath) {
        return new GeoItemReader(filePath);
    }
}
