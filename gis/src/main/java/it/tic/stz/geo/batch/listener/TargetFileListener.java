package it.tic.stz.geo.batch.listener;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.listener.ChunkListener;
import org.springframework.batch.core.listener.StepExecutionListener;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.LongSupplier;

/** 파티션별 파일 처리 진행률. 반드시 StepScope로 등록한다. */
@Slf4j
public class TargetFileListener implements ChunkListener<Map<String, Object>, Map<String, Object>>,
        StepExecutionListener {

    public static final String TOTAL_COUNT_KEY = "targetFile.totalCount";
    private static final long LOG_INTERVAL_NANOS = TimeUnit.SECONDS.toNanos(10);

    private final LongSupplier nanoTime;
    private StepExecution stepExecution;
    private long committedReadCount;
    private long lastLogTime;
    private double lastLoggedPercent;
    private boolean logged;

    public TargetFileListener() {
        this(System::nanoTime);
    }

    TargetFileListener(LongSupplier nanoTime) {
        this.nanoTime = nanoTime;
    }

    @Override
    public void beforeStep(StepExecution stepExecution) {
        this.stepExecution = stepExecution;
        this.committedReadCount = stepExecution.getReadCount();
        this.logged = false;
    }

    @Override
    public void afterChunk(Chunk<Map<String, Object>> chunk) {
        // Batch 6의 afterChunk는 트랜잭션 안에서 호출된다. 커밋 성공 후에만 진행률을 갱신한다.
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                committedReadCount = stepExecution.getReadCount();
                logProgress(false);
            }
        });
    }

    @Override
    public ExitStatus afterStep(StepExecution stepExecution) {
        // 실패한 청크의 readCount가 StepExecution에 남아도 완료 처리 건수에 포함하지 않는다.
        logProgress(true);
        return null;
    }

    private void logProgress(boolean finished) {
        long total = stepExecution.getExecutionContext().getLong(TOTAL_COUNT_KEY, -1L);
        double percent = total > 0 ? committedReadCount * 100.0 / total
                : total == 0 && stepExecution.getStatus() == BatchStatus.COMPLETED ? 100.0 : 0.0;
        long now = nanoTime.getAsLong();
        if (!finished && logged && percent - lastLoggedPercent < 1.0
                && now - lastLogTime < LOG_INTERVAL_NANOS) {
            return;
        }

        String progress = total < 0 ? "확인 불가" : String.format(Locale.ROOT, "%.2f%%", percent);
        log.info("[{}] 처리={}/{} 진행률={} 상태={}", stepExecution.getStepName(),
                committedReadCount, total < 0 ? "미확인" : Long.toString(total),
                progress, stepExecution.getStatus());
        logged = true;
        lastLoggedPercent = percent;
        lastLogTime = now;
    }
}
