/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.batch
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 10. 8.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * - (주소기반지원서비스) 최초 적재 
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/10/08 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
package it.tic.stz.geo.batch.config;


import it.tic.stz.geo.batch.config.reader.GeoItemReader;
import it.tic.stz.geo.batch.listener.TargetDirectoryContextListener;
import it.tic.stz.geo.batch.listener.TargetFileListener;
import it.tic.stz.geo.batch.partitioner.RoadMapPartitioner;
import it.tic.stz.geo.batch.validator.ParametersValidator;
import it.tic.stz.geo.common.util.StzMap;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersValidator;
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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;

@Configuration
@RequiredArgsConstructor
public class RoadMapJobConfig {
    
    private final JobRepository jobRepository;
    private final PlatformTransactionManager tx;
    private final ParametersValidator parametersValidator;
    private final TargetDirectoryContextListener targetDirectoryContextListener;
    
    private final static String ROAD_MAP_JOB_KEY = "roadMapJobKey";
    private final static String ROAD_MAP_MASTER_STEP_KEY = "roadMapMasterStepKey";
    private final static String ROAD_MAP_SLAVE_STEP_KEY = "roadMapSlaveStepKey";
    private final static String ROAD_MAP_TASK_EXECUTOR = "roadMapTaskExecutor";
    
    
    
    @Bean(ROAD_MAP_JOB_KEY)
    public Job roadMapJob(@Qualifier(ROAD_MAP_MASTER_STEP_KEY) Step roadMapMasterStep, @Qualifier("roadMapGroupStep") Step roadMapGroupStep, DataSource dataSource) {
        Step prepare = new StepBuilder("roadMapPrepareStep", jobRepository)
                .allowStartIfComplete(true)
                .tasklet((contribution, context) -> {
                    JdbcTemplate jdbc = new JdbcTemplate(dataSource);
                    for (String table : java.util.List.of("ti_sgco_rnadr_mst", "ti_sgco_rnadr_dong")) {
                        jdbc.execute("ALTER TABLE public." + table + " " + """
                                ADD COLUMN IF NOT EXISTS bdtyp_cd text,
                                ADD COLUMN IF NOT EXISTS bd_mgt_sn text,
                                ADD COLUMN IF NOT EXISTS bsi_int_sn bigint,
                                ADD COLUMN IF NOT EXISTS bsi_zon_no text,
                                ADD COLUMN IF NOT EXISTS buld_nm text,
                                ADD COLUMN IF NOT EXISTS buld_nm_dc text,
                                ADD COLUMN IF NOT EXISTS bul_dpn_se text,
                                ADD COLUMN IF NOT EXISTS bul_eng_nm text,
                                ADD COLUMN IF NOT EXISTS emd_cd text,
                                ADD COLUMN IF NOT EXISTS gro_flo_co bigint,
                                ADD COLUMN IF NOT EXISTS li_cd text,
                                ADD COLUMN IF NOT EXISTS lnbr_mnnm bigint,
                                ADD COLUMN IF NOT EXISTS lnbr_slno bigint,
                                ADD COLUMN IF NOT EXISTS mntn_yn text,
                                ADD COLUMN IF NOT EXISTS mvmn_de text,
                                ADD COLUMN IF NOT EXISTS mvmn_resn text,
                                ADD COLUMN IF NOT EXISTS mvm_res_cd text,
                                ADD COLUMN IF NOT EXISTS ntfc_de text,
                                ADD COLUMN IF NOT EXISTS opert_de text,
                                ADD COLUMN IF NOT EXISTS pos_bul_nm text,
                                ADD COLUMN IF NOT EXISTS rds_man_no bigint,
                                ADD COLUMN IF NOT EXISTS rds_sig_cd text,
                                ADD COLUMN IF NOT EXISTS und_flo_co bigint
                                """);
                    }
                    jdbc.execute("CREATE INDEX IF NOT EXISTS idx_rnadr_mst_building_group ON public.ti_sgco_rnadr_mst (sig_cd, eqb_man_sn)");
                    return RepeatStatus.FINISHED;
                }, tx).build();
        return new JobBuilder(ROAD_MAP_JOB_KEY, jobRepository)
                .validator(parametersValidator)
                .start(prepare)
                .next(roadMapMasterStep)
                .next(roadMapGroupStep)
                .build();
    }
    
    @Bean(ROAD_MAP_TASK_EXECUTOR)
    public ThreadPoolTaskExecutor roadMapPartitionExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(4);
        executor.setThreadNamePrefix("roadMap-partition-");
        return executor;
    }
    
    @Bean
    @StepScope
    public RoadMapPartitioner roadMapPartitioner(DataSource dataSource, @Value("#{jobParameters['requestDate']}") String requestDate, @Value("#{jobParameters['baseDirectory']}") String baseDirectory) {
        RoadMapPartitioner roadMapPartitioner = new RoadMapPartitioner(requestDate, baseDirectory, false);
        roadMapPartitioner.setDataSource(dataSource);
        return roadMapPartitioner;
    }
    
    @Bean
    @StepScope
    public RoadMapPartitioner roadMapGroupPartitioner(DataSource dataSource,
            @Value("#{jobParameters['requestDate']}") String requestDate,
            @Value("#{jobParameters['baseDirectory']}") String baseDirectory) {
        RoadMapPartitioner partitioner = new RoadMapPartitioner(requestDate, baseDirectory, true);
        partitioner.setDataSource(dataSource);
        return partitioner;
    }

    @Bean
    public Step roadMapGroupStep(@Qualifier(ROAD_MAP_SLAVE_STEP_KEY) Step slave,
            @Qualifier(ROAD_MAP_TASK_EXECUTOR) ThreadPoolTaskExecutor executor,
            @Qualifier("roadMapGroupPartitioner") RoadMapPartitioner partitioner) {
        return new StepBuilder("roadMapGroupStep", jobRepository)
                .partitioner(ROAD_MAP_SLAVE_STEP_KEY, partitioner)
                .step(slave).gridSize(4).taskExecutor(executor).build();
    }

    @Bean(ROAD_MAP_MASTER_STEP_KEY)
    public Step roadMapMasterStep(@Qualifier(ROAD_MAP_SLAVE_STEP_KEY) Step roadMapSlaveStep, @Qualifier(ROAD_MAP_TASK_EXECUTOR)ThreadPoolTaskExecutor executor, @Qualifier("roadMapPartitioner") RoadMapPartitioner partitioner) {
        return new StepBuilder(ROAD_MAP_MASTER_STEP_KEY, jobRepository)
                .partitioner(ROAD_MAP_SLAVE_STEP_KEY,partitioner)
                .step(roadMapSlaveStep)
                .gridSize(4)
                .taskExecutor(executor)
                .build();
    }
    
    @Bean(ROAD_MAP_SLAVE_STEP_KEY)
    public Step roadMapSlaveStep(GeoItemReader geoItemReader, TargetFileListener targetFileListener, @Qualifier("roadMapItemWriter")JdbcBatchItemWriter<StzMap> roadMapItemWriter) {
        return new StepBuilder(ROAD_MAP_SLAVE_STEP_KEY, jobRepository)
                .<StzMap, StzMap>chunk(5000)
                .transactionManager(tx)
                .listener(targetFileListener)
                .reader(geoItemReader)
                .writer(roadMapItemWriter)
                .build();
    }
}
