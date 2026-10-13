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
import it.tic.stz.geo.batch.adapter.AddressLinkageAdapter;
import it.tic.stz.geo.batch.domain.RoadAsset.RoadAssetParam;
import kr.go.ads.client.ReceiveDatas;
import kr.go.ads.client.ReceiveData;
import it.tic.stz.geo.batch.domain.Sido;
import it.tic.stz.geo.common.util.StzMap;
import it.tic.stz.geo.common.util.UnzipUtil;
import it.tic.stz.geo.web.service.RestaurantSyncService;
import org.springframework.web.server.ResponseStatusException;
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

import java.io.Serializable;
import java.nio.file.Path;
import java.util.Map;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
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
    private final Job roadMapJob;
    private final Job linkageJob;
    private final JobRepository jobRepository;
    private final AddressLinkageAdapter addressLinkageAdapter;
    private final RestaurantSyncService restaurantSyncService;
    
    
    private static final String RESPONSE_SUCCESS = "P0000";
    private static final String RESPONSE_ALREADY_RECEIVED = "P1000";
    
    public GisController(JobOperator jobOperator, @Qualifier("geoJob") Job geoJob, @Qualifier("flatfileJob") Job flatfileJob, @Qualifier("roadMapJobKey") Job roadMapJob, @Qualifier("linkageJobKey") Job linkageJob, JobRepository jobRepository, AddressLinkageAdapter addressLinkageAdapter, RestaurantSyncService restaurantSyncService) {
        this.jobOperator = jobOperator;
        this.geoJob = geoJob;
        this.flatfileJob = flatfileJob;
        this.roadMapJob = roadMapJob;
        this.linkageJob = linkageJob;
        this.jobRepository = jobRepository;
        this.addressLinkageAdapter = addressLinkageAdapter;
        this.restaurantSyncService = restaurantSyncService;
    }
    
    @Operation(summary = "서버 상태 값 체크", description = "클라이언트 측에서 서버 상태 값을 확인하는 API")
    @GetMapping("status")
    public String getServerStatus() {
        return "Welcome My Service";
    }
    
    @Deprecated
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
    
    @Operation(summary = "shp 리더", description = "신규 파일을 디비로 삽입")
    @PostMapping("/road/update")
    public Long roadMapBatchRun(@Parameter(description = "baseDirectory: 기본 디렉터리, requestDate: yyyyMMdd 형식의 날짜", required = true) @RequestBody Map<String, Object> params) throws JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        String baseDirectory = (String) params.get("baseDirectory");
        String requestDate = (String) params.get("requestDate");
        JobParameters jp = new JobParametersBuilder()
                .addString("baseDirectory", baseDirectory)
                .addString("requestDate", requestDate)
                .toJobParameters();
        JobExecution start = jobOperator.start(roadMapJob, jp);
        return start.getId();
    }
    
    @Operation(summary = "수신 주소자료 적재", description = "이미 압축 해제된 자료 기준일 폴더의 SHP와 TXT를 적재합니다.")
    @PostMapping("/linkage/import")
    public Long linkageImport(@RequestBody Map<String, String> params) throws Exception {
        String requestDate = params.get("requestDate");
        if (requestDate == null || !requestDate.matches("[0-9]{8}")) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "requestDate는 yyyyMMdd 형식이어야 합니다.");
        JobParameters parameters = new JobParametersBuilder().addString("requestDate", requestDate).toJobParameters();
        return jobOperator.start(linkageJob, parameters).getId();
    }

    @Operation(summary = "ASDClient 다운로드 요청", description = "주소자료 다운로드와 압축 해제 후 자료 기준일별 연계 배치를 시작합니다.")
    @PostMapping("/download")
    public String download(@Parameter(description = "dataCode가 비어 있으면 활성화된 전체 자료를 다운로드합니다.") @RequestBody(required = false) RoadAssetParam params) {
        try {
            List<ReceiveDatas> results = addressLinkageAdapter.downloadCall(params);
            Set<String> requestDates = new TreeSet<>();
            for (ReceiveDatas result : results) {
                if (result.getResult() != 0) throw new IllegalStateException("다운로드 요청 실패: " + result.getResCode());
                if (RESPONSE_ALREADY_RECEIVED.equals(result.getResCode())) continue;
                if (!RESPONSE_SUCCESS.equals(result.getResCode())) throw new IllegalStateException("다운로드 응답 오류: " + result.getResCode());
                for (ReceiveData file : result.getReceiveDatas()) {
                    if (!RESPONSE_SUCCESS.equals(file.getResCode())) throw new IllegalStateException("파일 수신 실패: " + file.getResCode());
                    Path zipFile = Path.of(file.getFilePath());
                    String fileName = zipFile.getFileName().toString();
                    if (!fileName.regionMatches(true, fileName.length() - 4, ".zip", 0, 4)) throw new IllegalStateException("ZIP 파일이 아닙니다: " + zipFile);
                    Path directory = zipFile.getParent().resolve(fileName.substring(0, fileName.length() - 4));
                    UnzipUtil.unzip(zipFile.toString(), directory.toString());
                    requestDates.add(file.getFileDate());
                    log.info("주소자료 압축 해제 완료: {}", directory);
                }
            }
            for (String requestDate : requestDates) {
                JobParameters jobParameters = new JobParametersBuilder().addString("requestDate", requestDate).toJobParameters();
                JobExecution execution = jobOperator.start(linkageJob, jobParameters);
                log.info("주소자료 연계 배치 시작: requestDate={}, executionId={}", requestDate, execution.getId());
            }
            return "OK";
        } catch (Exception e) {
            throw new IllegalStateException("주소자료 다운로드, 압축 해제 또는 배치 시작에 실패했습니다.", e);
        }
    }
    
    @Operation(summary = "법정동 및 시군구 코드", description = "gis 관련 마스터 정보 파일을 디비로 읽는 API")
    @PostMapping("/legal/import")
    public Long legalBatchRun(@Parameter(name = "filePath", description = "/Volumes/Public/" , required = true)@RequestBody String filePath
    ,@Parameter(name = "type", description = "SIDO" , required = true)@RequestBody String type) throws JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        JobParameters jp = new JobParametersBuilder()
                .addString("type", type.isBlank() ? "SIDO" : type)
                .addString("filePath", filePath)
                .toJobParameters();
        JobExecution start = jobOperator.start(flatfileJob, jp);
        return start.getId();
    }
    
    @Operation(summary = "음식점 변동 데이터 적재", description = "API 조회 후 MyBatis MERGE로 저장하고 완료 결과를 반환합니다.")
    @PostMapping("/restaurants/import")
    public StzMap restaurantImport(@RequestBody StzMap params) {
        int pageSize = 100;
        String requestedPageSize = params.getString("pageSize");
        if (!requestedPageSize.isBlank()) {
            try {
                pageSize = Integer.parseInt(requestedPageSize);
            } catch (NumberFormatException e) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "pageSize는 정수여야 합니다.");
            }
        }
        String from = params.getString("updatedFrom");
        String before = params.getString("updatedBefore");
        try {
            RestaurantSyncService.validate(from, before, pageSize);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        return restaurantSyncService.sync(from, before, pageSize);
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
