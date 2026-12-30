/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.batch.config
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 10. 12.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * - (주소기반지원서비스) 전체 적재 후 일변동 zip 데이터를 가져오는 config
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/10/12 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
package it.tic.stz.geo.batch.config;


import it.tic.stz.geo.batch.listener.AddrCacheListener;
import it.tic.stz.geo.batch.partitioner.AddressLinkagePartitioner;
import it.tic.stz.geo.batch.config.reader.GeoItemReader;
import it.tic.stz.geo.common.util.StzMap;
import lombok.RequiredArgsConstructor;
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

import java.nio.file.Path;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.ItemWriter;

@Configuration
@RequiredArgsConstructor
public class AddressLinkageJobConfig {

    private static final String LINKAGE_TASK_EXECUTOR = "linkageTaskExec";
    private final JobRepository jobRepository;
    private final PlatformTransactionManager tx;
    
    private final static String LINKAGE_JOB_KEY = "linkageJobKey";
    private final static String LINKAGE_STEP_MASTER_KEY = "linkageStepMasterKey";
    private final static String LINKAGE_STEP_SLAVE_KEY = "linkageStepSlaveKey";
    
    
    @Bean(LINKAGE_JOB_KEY)
    public Job linkageJob(@Qualifier(LINKAGE_STEP_MASTER_KEY) Step linkageStepMaster,
                          @Qualifier("linkageTextMasterStep") Step linkageTextMasterStep, @Qualifier("addrCacheListener") AddrCacheListener listener) {
        return new JobBuilder(LINKAGE_JOB_KEY,jobRepository)
                .listener(listener)
                .start(linkageStepMaster)
                .next(linkageTextMasterStep)
                .build();
    }
    
    
    @Bean(LINKAGE_TASK_EXECUTOR)
    public ThreadPoolTaskExecutor roadMapPartitionExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(4);
        executor.setThreadNamePrefix("linkage-partition-");
        return executor;
    }
    
    @Bean
    @StepScope
    public AddressLinkagePartitioner addressLinkagePartitioner(@Value("${address.linkage.download-directory}") String downloadDirectory, @Value("#{jobParameters['requestDate']}") String requestDate, @Value("#{jobParameters['baseDirectory']}") String baseDirectory) {
        return new AddressLinkagePartitioner(baseDirectory == null || baseDirectory.isBlank() ? Path.of(downloadDirectory).resolve(requestDate).toString() : baseDirectory);
    }

    @Bean(LINKAGE_STEP_MASTER_KEY)
    public Step linkageStepMaster(@Qualifier(LINKAGE_STEP_SLAVE_KEY) Step linkageStepSlave, @Qualifier(LINKAGE_TASK_EXECUTOR) ThreadPoolTaskExecutor executor, @Qualifier("addressLinkagePartitioner") AddressLinkagePartitioner addressLinkagePartitioner) {
        return new StepBuilder(LINKAGE_STEP_MASTER_KEY, jobRepository)
                .partitioner(LINKAGE_STEP_SLAVE_KEY, addressLinkagePartitioner)
                .step(linkageStepSlave)
                .gridSize(4)
                .taskExecutor(executor)
                .build();
    }
    
    
    @Bean(LINKAGE_STEP_SLAVE_KEY)
    public Step linkageStepSlave(GeoItemReader geoItemReader, @Qualifier("addressLinkageItemWriter") JdbcBatchItemWriter<StzMap> addressLinkageItemWriter) {
        return new StepBuilder(LINKAGE_STEP_SLAVE_KEY, jobRepository)
                .<StzMap, StzMap>chunk(3000)
                .transactionManager(tx)
                .reader(geoItemReader)
                .writer(addressLinkageItemWriter)
                .build();
    }
    @Bean
    @StepScope
    public AddressLinkagePartitioner addressLinkageTextPartitioner(@Value("${address.linkage.download-directory}") String downloadDirectory, @Value("#{jobParameters['requestDate']}") String requestDate, @Value("#{jobParameters['baseDirectory']}") String baseDirectory) {
        return new AddressLinkagePartitioner(baseDirectory == null || baseDirectory.isBlank() ? Path.of(downloadDirectory).resolve(requestDate).toString() : baseDirectory, ".txt");
    }

    @Bean
    public Step linkageTextMasterStep(@Qualifier("linkageTextWorkerStep") Step worker, @Qualifier(LINKAGE_TASK_EXECUTOR) ThreadPoolTaskExecutor executor, @Qualifier("addressLinkageTextPartitioner") AddressLinkagePartitioner partitioner) {
        return new StepBuilder("linkageTextMasterStep", jobRepository)
                .partitioner("linkageTextWorkerStep", partitioner)
                .step(worker)
                .gridSize(4)
                .taskExecutor(executor)
                .build();
    }

    @Bean
    public Step linkageTextWorkerStep(@Qualifier("sidoFileItemReader") FlatFileItemReader<StzMap> reader, @Qualifier("FLAT_FILE_COMMON") ItemWriter<StzMap> writer) {
        return new StepBuilder("linkageTextWorkerStep", jobRepository)
                .<StzMap, StzMap>chunk(3000)
                .transactionManager(tx)
                .reader(reader)
                .writer(writer)
                .build();
    }

}
