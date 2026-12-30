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


import it.tic.stz.geo.common.util.StzMap;
import it.tic.stz.geo.batch.config.reader.DataGoItemReader;
import it.tic.stz.geo.batch.config.processor.RestaurantItemProcessor;
import it.tic.stz.geo.batch.validator.FlatFileParametersValidator;
import it.tic.stz.geo.web.client.DataGoClient;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.beans.factory.annotation.Value;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.flow.FlowExecutionStatus;
import org.springframework.batch.core.job.flow.JobExecutionDecider;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemWriter;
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
    private final static String FLAT_FILE_JOB_KEY = "flatfileJob";
    private final static String FLAT_FILE_COMMON_STEP_KEY = "flatfileCommonStep";
    private final static String FLAT_FILE_SIDO_STEP_KEY = "flatfileSidoStep";

    @Bean
    public JobExecutionDecider fileTypeDecider() {
        return (jobExecution, stepExecution) -> {
            String type = jobExecution.getJobParameters().getString("type");

            if (type == null || type.isBlank()) {
                return new FlowExecutionStatus("INVALID");
            }

            return new FlowExecutionStatus(type);
        };
    }


    @Bean(FLAT_FILE_JOB_KEY)
    public Job flatFileJob(@Qualifier(FLAT_FILE_SIDO_STEP_KEY) Step sidoStep, @Qualifier(FLAT_FILE_COMMON_STEP_KEY) Step commonStep, @Qualifier("fileTypeDecider")JobExecutionDecider fileTypeDecider) {
        return new JobBuilder( FLAT_FILE_JOB_KEY, jobRepository)
                .validator(new FlatFileParametersValidator())
                .start(fileTypeDecider).on("SIDO").to(sidoStep)
                .from(fileTypeDecider).on("RESTAURANTS").to(commonStep)
                .from(fileTypeDecider).on("*").fail()
                .end()
                .build();
    }

    @Bean(FLAT_FILE_SIDO_STEP_KEY)
    public Step flatFileSidoStep(@Qualifier("sidoFileItemReader") FlatFileItemReader<StzMap> fileItemReader, @Qualifier("FLAT_FILE_COMMON") ItemWriter<StzMap> commonItemWriter) {
        return new StepBuilder(FLAT_FILE_SIDO_STEP_KEY, jobRepository)
                .<StzMap, StzMap>chunk(3000)
                .transactionManager(tx)
                .reader(fileItemReader)
                .writer(commonItemWriter)
                .build();
    }

    @Bean(FLAT_FILE_COMMON_STEP_KEY)
    public Step flatfileCommonStep(
            DataGoItemReader dataGoItemReader,
            @Qualifier("FLAT_FILE_COMMON") ItemWriter<StzMap> commonItemWriter) {
        return new StepBuilder(FLAT_FILE_COMMON_STEP_KEY, jobRepository)
                .<StzMap, StzMap>chunk(100)
                .transactionManager(tx)
                .reader(dataGoItemReader)
                .processor(new RestaurantItemProcessor())
                .writer(commonItemWriter)
                .build();
    }



    @Bean
    @StepScope
    public DataGoItemReader dataGoItemReader(
            DataGoClient client,
            @Value("${data-go.apiKey}") String serviceKey,
            @Value("#{jobParameters['updatedFrom']}") String updatedFrom,
            @Value("#{jobParameters['updatedBefore']}") String updatedBefore,
            @Value("#{jobParameters['pageSize'] ?: 100}") Long pageSize) {
        return new DataGoItemReader(client, serviceKey, updatedFrom, updatedBefore, Math.toIntExact(pageSize));
    }
}
