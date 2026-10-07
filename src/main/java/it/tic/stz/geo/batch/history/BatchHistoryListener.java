package it.tic.stz.geo.batch.history;

import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.listener.JobExecutionListener;
import org.springframework.batch.core.listener.StepExecutionListener;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;
import java.util.UUID;

@Component
public class BatchHistoryListener implements JobExecutionListener, StepExecutionListener {
    public static final String RUN_ID = "history.runId";
    private final JdbcTemplate jdbc;
    private final TransactionTemplate transaction;

    public BatchHistoryListener(DataSource dataSource, PlatformTransactionManager tx) {
        jdbc = new JdbcTemplate(dataSource);
        transaction = new TransactionTemplate(tx);
        transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    @Override
    public void beforeJob(JobExecution job) {
        UUID runId = UUID.randomUUID();
        job.getExecutionContext().putString(RUN_ID, runId.toString());
        var p = job.getJobParameters();
        transaction.executeWithoutResult(status -> jdbc.update("""
                INSERT INTO public.tb_batch_run_history
                (run_id, job_name, job_instance_id, job_execution_id, file_type,
                 source_path, file_pattern, request_date, status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'STARTED')
                """, runId, job.getJobInstance().getJobName(), job.getJobInstanceId(), job.getId(),
                p.getString("fileType"), source(job), p.getString("filePattern"), p.getString("requestDate")));
    }

    @Override
    public void beforeStep(StepExecution step) {
        saveStep(step, false);
    }

    @Override
    public ExitStatus afterStep(StepExecution step) {
        saveStep(step, true);
        return null;
    }

    @Override
    public void afterJob(JobExecution job) {
        transaction.executeWithoutResult(status -> {
            for (StepExecution step : job.getStepExecutions()) {
                writeStep(step, true);
            }
            jdbc.update("""
                    UPDATE public.tb_batch_run_history
                       SET status = ?, finished_at = CURRENT_TIMESTAMP, exit_code = ?, error_message = ?
                     WHERE run_id = ?
                    """, job.getStatus().name(), job.getExitStatus().getExitCode(),
                    job.getExitStatus().getExitDescription(), runId(job));
        });
    }

    private void saveStep(StepExecution step, boolean finished) {
        transaction.executeWithoutResult(status -> writeStep(step, finished));
    }

    private void writeStep(StepExecution step, boolean finished) {
        var context = step.getExecutionContext();
        Long affected = null;
        if (context.containsKey("enriched_count")) affected = context.getLong("enriched_count");
        else if (context.containsKey("mapped_count")) affected = context.getLong("mapped_count");
        String path = context.containsKey("filePath") ? context.getString("filePath") : source(step.getJobExecution());
        jdbc.update("""
                INSERT INTO public.tb_batch_step_history
                (run_id, step_execution_id, step_name, target_table, source_path, status,
                 finished_at, read_count, write_count, skip_count, affected_count, exit_code, error_message)
                VALUES (?, ?, ?, ?, ?, ?, CASE WHEN ? THEN CURRENT_TIMESTAMP ELSE NULL END, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (run_id, step_execution_id) DO UPDATE
                   SET status = EXCLUDED.status,
                       finished_at = COALESCE(tb_batch_step_history.finished_at, EXCLUDED.finished_at),
                       read_count = EXCLUDED.read_count, write_count = EXCLUDED.write_count,
                       skip_count = EXCLUDED.skip_count, affected_count = EXCLUDED.affected_count,
                       exit_code = EXCLUDED.exit_code, error_message = EXCLUDED.error_message
                """, runId(step.getJobExecution()), step.getId(), step.getStepName(), targetTable(step), path,
                finished ? step.getStatus().name() : "STARTED", finished, step.getReadCount(), step.getWriteCount(),
                step.getSkipCount(), affected, step.getExitStatus().getExitCode(), step.getExitStatus().getExitDescription());
    }

    public static String targetTable(StepExecution step) {
        String name = step.getStepName();
        if (name.equals("addressExtraStep") || name.equals("addressEnrichmentStep")) return "public.tb_address";
        if (name.equals("addressDetailMappingStep")) return "public.tb_address_detail";
        if (name.startsWith("geoSlaveStep")) return "public.tb_buld_intgr_info";
        if (!name.equals("flatfileStep")) return null;
        String type = step.getJobExecution().getJobParameters().getString("fileType");
        return switch (type) {
            case "SIDO" -> "public.tb_sido";
            case "ROAD_CODE" -> "public.tb_road_code";
            case "ADDRESS" -> "public.tb_address";
            case "ADDRESS_JIBUN" -> "public.tb_address_jibun";
            case "ADDRESS_DETAIL" -> "public.tb_address_detail";
            default -> throw new IllegalArgumentException("지원하지 않는 fileType: " + type);
        };
    }

    private static UUID runId(JobExecution job) {
        return UUID.fromString(job.getExecutionContext().getString(RUN_ID));
    }

    private static String source(JobExecution job) {
        var p = job.getJobParameters();
        String path = p.getString("filePath");
        if (path == null) path = p.getString("directoryPath");
        if (path == null) path = p.getString("baseDirectory");
        return path;
    }
}
