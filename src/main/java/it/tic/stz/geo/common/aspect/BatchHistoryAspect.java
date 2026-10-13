package it.tic.stz.geo.common.aspect;

import it.tic.stz.geo.common.service.BatchHistoryService;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
public class BatchHistoryAspect {
    private final BatchHistoryService batchHistoryService;

    @AfterReturning(pointcut = "@annotation(batchHistory)", argNames = "joinPoint,batchHistory")
    public void recordReturn(JoinPoint joinPoint, BatchHistory batchHistory) {
        batchHistoryService.recordReturn(
                batchHistory.type(),
                batchHistory.value().isBlank() ? joinPoint.getSignature().getName() : batchHistory.value(),
                joinPoint.getSignature().toLongString(),
                batchHistory.targetTable().isBlank() ? null : batchHistory.targetTable());
    }
}
