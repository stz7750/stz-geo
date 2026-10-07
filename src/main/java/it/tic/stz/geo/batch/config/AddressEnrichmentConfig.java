package it.tic.stz.geo.batch.config;

import it.tic.stz.geo.batch.history.BatchHistoryListener;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class AddressEnrichmentConfig {
    private final JobRepository jobRepository;
    private final PlatformTransactionManager tx;

    @Bean
    public Step addressEnrichmentStep(@Qualifier("addressEnrichmentTasklet") Tasklet tasklet, BatchHistoryListener history) {
        return new StepBuilder("addressEnrichmentStep", jobRepository)
                .tasklet(tasklet, tx)
                .listener(history)
                .build();
    }

    @Bean
    public Tasklet addressEnrichmentTasklet(DataSource dataSource) {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        return (contribution, context) -> {
            int updated = jdbc.update("""
                    UPDATE public.tb_address a
                       SET sido_name_ko = r.sido_name_ko,
                           sido_name_en = r.sido_name_en,
                           sigungu_name_ko = r.sigungu_name_ko,
                           sigungu_name_en = r.sigungu_name_en,
                           emd_name_ko = r.emd_name_ko,
                           emd_name_en = r.emd_name_en,
                           road_name_ko = r.road_name_ko,
                           road_name_en = r.road_name_en,
                           updated_at = CURRENT_TIMESTAMP
                      FROM public.tb_road_code r
                     WHERE a.road_code = r.road_code
                       AND a.emd_seq = r.emd_seq
                       AND ROW(a.sido_name_ko, a.sido_name_en,
                               a.sigungu_name_ko, a.sigungu_name_en,
                               a.emd_name_ko, a.emd_name_en,
                               a.road_name_ko, a.road_name_en)
                           IS DISTINCT FROM
                           ROW(r.sido_name_ko, r.sido_name_en,
                               r.sigungu_name_ko, r.sigungu_name_en,
                               r.emd_name_ko, r.emd_name_en,
                               r.road_name_ko, r.road_name_en)
                    """);
            contribution.getStepExecution().getExecutionContext().putLong("enriched_count", updated);
            log.info("주소 한·영 명칭 보강: {}건", updated);
            return RepeatStatus.FINISHED;
        };
    }
}
