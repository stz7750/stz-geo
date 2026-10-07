package it.tic.stz.geo.web.controller;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import javax.sql.DataSource;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/geo/history")
public class BatchHistoryController {
    private final JdbcTemplate jdbc;

    public BatchHistoryController(DataSource dataSource) {
        jdbc = new JdbcTemplate(dataSource);
    }

    @GetMapping
    public List<Map<String, Object>> runs(
            @RequestParam(required = false) String fileType,
            @RequestParam(required = false) String targetTable,
            @RequestParam(required = false) Long jobExecutionId,
            @RequestParam(defaultValue = "50") int limit) {
        if (limit < 1 || limit > 200) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "limit은 1~200입니다.");
        }
        return jdbc.queryForList("""
                SELECT r.*, (r.status = 'COMPLETED') AS completed
                  FROM public.tb_batch_run_history r
                 WHERE (CAST(? AS text) IS NULL OR r.file_type = ?)
                   AND (CAST(? AS text) IS NULL OR EXISTS (
                       SELECT 1 FROM public.tb_batch_step_history s
                        WHERE s.run_id = r.run_id AND s.target_table = ?))
                   AND (CAST(? AS bigint) IS NULL OR r.job_execution_id = ?)
                 ORDER BY r.started_at DESC, r.run_id
                 LIMIT ?
                """, fileType, fileType, targetTable, targetTable, jobExecutionId, jobExecutionId, limit);
    }

    @GetMapping("/{runId}")
    public Map<String, Object> run(@PathVariable UUID runId) {
        var rows = jdbc.queryForList("""
                SELECT *, (status = 'COMPLETED') AS completed
                  FROM public.tb_batch_run_history WHERE run_id = ?
                """, runId);
        if (rows.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "실행 이력이 없습니다.");
        return Map.of("run", rows.getFirst(), "steps", jdbc.queryForList("""
                SELECT *, (status = 'COMPLETED') AS completed
                  FROM public.tb_batch_step_history WHERE run_id = ? ORDER BY history_id
                """, runId));
    }
}
