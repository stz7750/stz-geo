/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.web.controller
 * 👤 AUTHOR   : gimtaehun
 * 🕒 CREATED  : 26. 8. 30.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * -
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/08/30 | Author : gimtaehun | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
package it.tic.stz.geo.web.controller;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.tags.Tag;
import it.tic.stz.geo.batch.config.GeoConfig;
import it.tic.stz.geo.batch.config.reader.FlatFileResources;
import it.tic.stz.geo.batch.domain.Sido;
import it.tic.stz.geo.common.FlatFileType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.InvalidJobParametersException;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.*;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.Serializable;
import java.util.Map;
@OpenAPIDefinition(
        info = @Info(title = "GEO API 명세서",
                description = "API 명세서",
                version = "v1"))
@RestController
@Slf4j
@RequestMapping("/geo")
@Tag(name = "geo API", description = "좌표,주소 정보 확인")
public class GisController {
    
    
    private final JobOperator jobOperator;
    private final Job geoJob;
    private final Job flatfileJob;
    private final JobRepository jobRepository;
    
    public GisController(JobOperator jobOperator, @Qualifier("geoJob") Job geoJob, @Qualifier("flatfileJob") Job flatfileJob, JobRepository jobRepository) {
        this.jobOperator = jobOperator;
        this.geoJob = geoJob;
        this.flatfileJob = flatfileJob;
        this.jobRepository = jobRepository;
    }
    
    @Operation(summary = "서버 상태 값 체크", description = "클라이언트 측에서 서버 상태 값을 확인하는 API")
    @GetMapping("status")
    public String getServerStatus() {
        return "Welcome My Service";
    }
    
    @Operation(summary = "shp 리더", description = "신규 파일을 디비로 삽입")
    @PostMapping("/update")
    public Long geoBatchRun(@Parameter(description = "baseDirectory: 기본 디렉터리, requestDate: yyyyMMdd 형식의 날짜", required = true) @RequestBody Map<String, Object> params) throws JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        String baseDirectory = (String) params.get("baseDirectory");
        String requestDate = (String) params.get("requestDate");
        JobParameters jp = new JobParametersBuilder()
                .addString("baseDirectory", baseDirectory)
                .addString("requestDate", requestDate)
                .toJobParameters();
        JobExecution start = jobOperator.start(geoJob, jp);
        return start.getId();
    }
    
    @Operation(summary = "코드 데이터 및 메타 데이터", description = "gis 관련 마스터 정보 파일을 디비로 읽는 API")
    @PostMapping("/legal/import")
    public Long legalBatchRun(@RequestBody Map<String, String> params) throws JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        String filePath = params.get("filePath");
        String fileType = params.get("fileType");
        if (fileType == null || fileType.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "fileType은 필수입니다.");
        }
        FlatFileType type = null;
        try {
            type = FlatFileType.valueOf(fileType);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "지원하지 않는 fileType입니다.", e);
        }
        String directoryPath = params.get("directoryPath");
        String filePattern = params.get("filePattern");
        try {
            FlatFileResources.resolve(
                    filePath, directoryPath, filePattern, type);
            if (type == FlatFileType.ADDRESS) {
                it.tic.stz.geo.batch.config.AddressExtraConfig.extraResources(filePath, directoryPath);
            }
        } catch (IOException | IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
        JobParametersBuilder builder = new JobParametersBuilder()
                .addString("fileType", type.name());
        if (filePath != null && !filePath.isBlank()) {
            builder.addString("filePath", filePath);
        } else {
            builder.addString("directoryPath", directoryPath)
                    .addString("filePattern", filePattern == null || filePattern.isBlank()
                            ? type.filePattern() : filePattern);
        }
        String requestId = params.get("requestId");
        if (requestId != null && !requestId.isBlank()) {
            builder.addString("requestId", requestId);
        }
        JobParameters jp = builder.toJobParameters();
        JobExecution start = jobOperator.start(flatfileJob, jp);
        return start.getId();
    }
    
    @Operation(
        summary = "배치 중단 요청", description = """
                실행 ID에 해당하는 배치에 중단을 요청합니다.
                응답은 중단 요청 접수 결과이며, 즉시 중단 완료를 의미하지 않습니다.
                실제 중단 완료 여부는 배치 실행 상태가 STOPPED인지 확인해야 합니다.
                """
    )
    @PostMapping("/jobs/{executionId}/stop")
    public ResponseEntity<?> stopJob(@PathVariable long executionId) {
        JobExecution execution = jobRepository.getJobExecution(executionId);
    
        if (execution == null) {
            return ResponseEntity.notFound().build();
        }
    
        try {
            boolean accepted = jobOperator.stop(execution);
    
            return ResponseEntity.accepted().body(Map.of(
                    "executionId", executionId,
                    "stopRequested", accepted
            ));
        } catch (JobExecutionNotRunningException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("실행 중인 배치가 아닙니다.");
        }
    }
}
