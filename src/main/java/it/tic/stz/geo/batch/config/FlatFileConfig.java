/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.batch.config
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
package it.tic.stz.geo.batch.config;


import it.tic.stz.geo.batch.config.reader.CustomFlatFileItemReader;
import it.tic.stz.geo.batch.domain.Sido;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.configuration.JobRegistry;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@Slf4j
@RequiredArgsConstructor
public class FlatFileConfig {
    
    private final JobRepository jobRepository;
    private final PlatformTransactionManager tx;
    private final CustomFlatFileItemReader fileItemReader;
    private final static String FLAT_FILE_JOB_KEY = "flatfileJob";
    private final static String FLAT_FILE_STEP_KEY = "flatfileStep";
    
    @Bean(FLAT_FILE_JOB_KEY)
    public Job flatFileJob(Step flatfileStep) {
        return new JobBuilder( FLAT_FILE_JOB_KEY, jobRepository)
                .start(flatfileStep)
                .build();
    }
    
    @Bean(FLAT_FILE_STEP_KEY)
    public Step flatFileStep(FlatFileItemReader<Sido> fileItemReader, @Qualifier("sidoKey") ItemWriter<Sido> sidoItemWriter) {
        return new StepBuilder(FLAT_FILE_STEP_KEY , jobRepository)
                .<Sido, Sido>chunk(3000)
                .reader(fileItemReader)
                .transactionManager(tx)
                .writer(sidoItemWriter)
                .build();
    }
    
    
}
