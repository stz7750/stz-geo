/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.batch.config
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 10. 12.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * - 전체 적재 후 일변동 zip 데이터를 가져오는 config
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/10/12 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
package it.tic.stz.geo.batch.config;


import it.tic.stz.geo.common.util.StzMap;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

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
    public Job linkageJob(@Qualifier(LINKAGE_STEP_MASTER_KEY) Step linkageStepMaster) {
        return new JobBuilder(LINKAGE_JOB_KEY,jobRepository)
                .start(linkageStepMaster)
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
    
    @Bean(LINKAGE_STEP_MASTER_KEY)
    public Step linkageStepMaster(@Qualifier(LINKAGE_STEP_SLAVE_KEY) Step linkageStepSlave, @Qualifier(LINKAGE_TASK_EXECUTOR) ThreadPoolTaskExecutor executor) {
        return new StepBuilder(LINKAGE_STEP_MASTER_KEY, jobRepository)
                .partitioner(null)
                .step(linkageStepSlave)
                .gridSize(4)
                .taskExecutor(executor)
                .build();
    }
    
    
    @Bean(LINKAGE_STEP_SLAVE_KEY)
    public Step linkageStepSlave() {
        return new StepBuilder(LINKAGE_STEP_SLAVE_KEY, jobRepository)
                .<StzMap, StzMap>chunk(3000)
                .transactionManager(tx)
                .reader(null)
                .writer(null)
                .build();
    }
}
