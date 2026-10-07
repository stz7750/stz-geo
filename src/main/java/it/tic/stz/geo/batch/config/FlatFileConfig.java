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


import it.tic.stz.geo.batch.history.BatchHistoryListener;
import it.tic.stz.geo.common.FlatFileType;
import org.springframework.batch.core.job.flow.JobExecutionDecider;
import org.springframework.batch.core.job.flow.FlowExecutionStatus;
import it.tic.stz.geo.common.util.StzMap;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.file.MultiResourceItemReader;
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
    private final static String FLAT_FILE_JOB_KEY = "flatfileJob";
    private final static String FLAT_FILE_STEP_KEY = "flatfileStep";
    
    @Bean(FLAT_FILE_JOB_KEY)
    public Job flatFileJob(@Qualifier(FLAT_FILE_STEP_KEY) Step flatfileStep,
                          @Qualifier("addressEnrichmentStep") Step enrichmentStep,
                          @Qualifier("addressDetailMappingStep") Step mappingStep,
                          @Qualifier("addressExtraStep") Step extraStep, BatchHistoryListener history) {
        JobExecutionDecider afterImport = fileTypeDecider();
        return new JobBuilder(FLAT_FILE_JOB_KEY, jobRepository)
                .listener(history)
                .start(flatfileStep)
                .next(afterImport)
                    .on("SIDO").end()
                .from(afterImport)
                    .on("ROAD_CODE").to(enrichmentStep)
                .from(afterImport)
                    .on("ADDRESS").to(extraStep)
                .next(enrichmentStep)
                .from(afterImport)
                    .on("ADDRESS_JIBUN").to(mappingStep)
                .from(afterImport)
                    .on("ADDRESS_DETAIL").to(mappingStep)
                .end()
                .build();
    }

    private JobExecutionDecider fileTypeDecider() {
        return (jobExecution, stepExecution) -> new FlowExecutionStatus(
                FlatFileType.valueOf(jobExecution.getJobParameters().getString("fileType")).name());
    }

    @Bean(FLAT_FILE_STEP_KEY)
    public Step flatFileStep(@Qualifier("fileItemReader") MultiResourceItemReader<StzMap> fileItemReader, @Qualifier("sidoKey") ItemWriter<StzMap> sidoItemWriter, BatchHistoryListener history) {
        return new StepBuilder(FLAT_FILE_STEP_KEY , jobRepository)
                .<StzMap, StzMap>chunk(3000)
                .reader(fileItemReader)
                .transactionManager(tx)
                .writer(sidoItemWriter)
                .listener(history)
                .build();
    }
    
    
}
