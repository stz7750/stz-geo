package it.tic.stz.geo.batch.config;

import it.tic.stz.geo.batch.history.BatchHistoryListener;
import it.tic.stz.geo.common.FlatFileType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class AddressDetailMappingConfig {
    private final JobRepository jobRepository;
    private final PlatformTransactionManager tx;

    @Bean
    public Step addressDetailMappingStep(
            @Qualifier("addressDetailMappingTasklet") Tasklet tasklet, BatchHistoryListener history) {
        return new StepBuilder("addressDetailMappingStep", jobRepository)
                .tasklet(tasklet, tx)
                .listener(history)
                .build();
    }

    @Bean
    @StepScope
    public Tasklet addressDetailMappingTasklet(
            DataSource dataSource,
            @Value("#{jobParameters['fileType']}") String fileType) {
        FlatFileType type = FlatFileType.valueOf(fileType);
        return (contribution, context) -> {
            if (type == FlatFileType.SIDO) {
                return RepeatStatus.FINISHED;
            }
            var result = new JdbcTemplate(dataSource).queryForMap("""
                    WITH candidates AS (
                        SELECT d.detail_id,
                               min(a.address_id) AS address_id,
                               count(DISTINCT a.address_id) AS match_count
                        FROM public.tb_address_detail d
                        LEFT JOIN public.tb_address a
                          ON a.road_code = d.road_code
                         AND a.level_code = d.level_code
                         AND a.building_main_no = d.building_main_no
                         AND a.building_sub_no = d.building_sub_no
                         AND EXISTS (
                             SELECT 1 FROM public.tb_address_jibun j
                             WHERE j.address_id = a.address_id
                               AND j.is_primary
                               AND j.legal_dong_code = d.legal_dong_code
                         )
                        WHERE d.address_id IS NULL
                        GROUP BY d.detail_id
                    ), mapped AS (
                        UPDATE public.tb_address_detail d
                           SET address_id = c.address_id,
                               updated_at = CURRENT_TIMESTAMP
                          FROM candidates c
                         WHERE d.detail_id = c.detail_id
                           AND d.address_id IS NULL
                           AND c.match_count = 1
                        RETURNING d.detail_id
                    )
                    SELECT (SELECT count(*) FROM mapped) AS mapped_count,
                           count(*) FILTER (WHERE match_count = 0) AS unmatched_count,
                           count(*) FILTER (WHERE match_count > 1) AS ambiguous_count
                    FROM candidates
                    """);
            var executionContext = contribution.getStepExecution().getExecutionContext();
            result.forEach((key, value) -> executionContext.putLong(key, ((Number) value).longValue()));
            log.info("상세주소 매핑 결과: {}", result);
            return RepeatStatus.FINISHED;
        };
    }
}
