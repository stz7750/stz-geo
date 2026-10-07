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


import it.tic.stz.geo.batch.history.BatchHistoryListener;
import it.tic.stz.geo.batch.config.processor.GeoItemProcessor;
import it.tic.stz.geo.batch.config.reader.GeoItemReader;
import it.tic.stz.geo.batch.listener.TargetDirectoryContextListener;
import it.tic.stz.geo.batch.listener.TargetFileListener;
import it.tic.stz.geo.batch.partitioner.SidoPartitioner;
import it.tic.stz.geo.batch.validator.ParametersValidator;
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
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.util.Map;


@Configuration
@RequiredArgsConstructor
@Slf4j
public class GeoConfig {
    
    private final JobRepository jobRepository;
    private final PlatformTransactionManager tx;
    private final TargetDirectoryContextListener targetDirectoryContextListener;
    private final ParametersValidator parametersValidator;
    
    private static final String GEO_JOB = "geoJob";
    private static final String GEO_MASTER_STEP = "geoMasterStep";
    private static final String GEO_SLAVE_STEP = "geoSlaveStep";
    
    
    
    
    @Bean
    public ThreadPoolTaskExecutor geoPartitionExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(4);
        executor.setThreadNamePrefix("geo-partition-");
        return executor;
    }
    
    @Bean
    @StepScope
    public SidoPartitioner sidoPartitioner(
            DataSource dataSource,
            @Value("#{jobExecutionContext['targetDirectory']}")
            String targetDirectory,
            @Value("#{jobParameters['requestDate']}")
            String requestDate
    ) {
        SidoPartitioner partitioner =
                new SidoPartitioner(targetDirectory, requestDate);
    
        partitioner.setDataSource(dataSource);
        return partitioner;
    }
    
    @Bean(name = GEO_JOB)
    public Job geoJob(@Qualifier(GEO_MASTER_STEP) Step geoMasterStep, BatchHistoryListener history) {
        return new JobBuilder(GEO_JOB, jobRepository)
                .validator(parametersValidator)
                .listener(targetDirectoryContextListener)
                .listener(history)
                .start(geoMasterStep)
                .build();
    } 
    
    @Bean(name = GEO_MASTER_STEP)
    public Step geoMasterStep(
        @Qualifier(GEO_SLAVE_STEP) Step geoSlaveStep, @Qualifier("geoPartitionExecutor") ThreadPoolTaskExecutor geoPartitionExecutor, SidoPartitioner sidoPartitioner, BatchHistoryListener history) {
        return new StepBuilder(GEO_MASTER_STEP, jobRepository)
                .listener(history)
                .partitioner(GEO_SLAVE_STEP, sidoPartitioner)
                .step(geoSlaveStep)
                .gridSize(4)
                .taskExecutor(geoPartitionExecutor)
                .build();
    }
    
    @Bean(name = GEO_SLAVE_STEP)
    public Step geoSlaveStep(GeoItemReader geoItemReader, @Qualifier("itemWriter")JdbcBatchItemWriter<Map<String, Object>> itemWriter,
                             TargetFileListener targetFileListener, BatchHistoryListener history) {
        return new StepBuilder(GEO_SLAVE_STEP, jobRepository)
                .<Map<String, Object> , Map<String, Object>>chunk(3000)
                .transactionManager(tx)
                .reader(geoItemReader)
                .processor(new GeoItemProcessor())
                .writer(itemWriter)
                .listener(targetFileListener)
                .listener(history)
                .build();
    }

    @Bean
    @StepScope
    public TargetFileListener targetFileListener() {
        return new TargetFileListener();
    }
    
    @Bean
    @StepScope
    public GeoItemReader geoItemReader(@Value("#{stepExecutionContext['filePath']}") String filePath) {
        return new GeoItemReader(filePath);
    }
}
