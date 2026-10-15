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
import it.tic.stz.geo.web.service.AddrService;
import it.tic.stz.geo.web.service.AddressLinkageService;
import it.tic.stz.geo.batch.domain.RoadAsset.RoadAssetParam;
import it.tic.stz.geo.common.util.StzMap;
import it.tic.stz.geo.web.service.RestaurantSyncService;
import it.tic.stz.geo.web.exception.ApiException;
import it.tic.stz.geo.web.exception.ExceptionMessage;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.InvalidJobParametersException;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.*;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@OpenAPIDefinition(
        info = @Info(title = "GEO API 명세서",
                description = "API 명세서",
                version = "v1"))
@RestController
@RequestMapping("/geo")
@Tag(name = "geo API", description = "좌표,주소 정보 확인")
public class GisController {
    
    
    private final JobOperator jobOperator;
    private final Job geoJob;
    private final Job flatfileJob;
    private final Job roadMapJob;
    private final Job linkageJob;
    private final JobRepository jobRepository;
    private final AddressLinkageService addressLinkageService;
    private final RestaurantSyncService restaurantSyncService;
    private final AddrService addrService;
    
    
    
    public GisController(JobOperator jobOperator, @Qualifier("geoJob") Job geoJob, @Qualifier("flatfileJob") Job flatfileJob, @Qualifier("roadMapJobKey") Job roadMapJob, @Qualifier("linkageJobKey") Job linkageJob,
                         JobRepository jobRepository, AddressLinkageService addressLinkageService, RestaurantSyncService restaurantSyncService, AddrService addrService) {
        this.jobOperator = jobOperator;
        this.geoJob = geoJob;
        this.flatfileJob = flatfileJob;
        this.roadMapJob = roadMapJob;
        this.linkageJob = linkageJob;
        this.jobRepository = jobRepository;
        this.addressLinkageService = addressLinkageService;
        this.restaurantSyncService = restaurantSyncService;
        this.addrService = addrService;
    }
    
    @Operation(summary = "서버 상태 값 체크", description = "클라이언트 측에서 서버 상태 값을 확인하는 API")
    @GetMapping("status")
    public String getServerStatus() {
        return "Welcome My Service";
    }
    
    @Operation(summary = "주소 검색", description = "클라이언트 측에서 검색한 주소와 매칭되는 관련 주소 리턴 API")
    @GetMapping("/address")
    public List<StzMap> getAddr(@RequestParam String search,
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "20") int size) {
        return addrService.getAddr(search, page, size);
    }
    
    @Deprecated
    @Operation(summary = "shp 리더", description = "신규 파일을 디비로 삽입")
    @PostMapping("/update")
    public Long geoBatchRun(@Parameter(description = "baseDirectory: 기본 디렉터리, requestDate: yyyyMMdd 형식의 날짜", required = true) @RequestBody StzMap params) throws JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        String baseDirectory = params.getString("baseDirectory");
        String requestDate = params.getString("requestDate");
        JobParameters jp = new JobParametersBuilder()
                .addString("baseDirectory", baseDirectory)
                .addString("requestDate", requestDate)
                .toJobParameters();
        JobExecution start = jobOperator.start(geoJob, jp);
        return start.getId();
    }
    
    @Operation(summary = "shp 리더", description = "신규 파일을 디비로 삽입")
    @PostMapping("/road/update")
    public Long roadMapBatchRun(@Parameter(description = "baseDirectory: 기본 디렉터리, requestDate: yyyyMMdd 형식의 날짜", required = true) @RequestBody StzMap params) throws JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        String baseDirectory = params.getString("baseDirectory");
        String requestDate = params.getString("requestDate");
        JobParameters jp = new JobParametersBuilder()
                .addString("baseDirectory", baseDirectory)
                .addString("requestDate", requestDate)
                .toJobParameters();
        JobExecution start = jobOperator.start(roadMapJob, jp);
        return start.getId();
    }
    
    @Operation(summary = "수신 주소자료 적재", description = "이미 압축 해제된 자료 기준일 폴더의 SHP와 TXT를 적재합니다.")
    @PostMapping("/linkage/import")
    public Long linkageImport(@RequestBody StzMap params) throws Exception {
        String requestDate = params.getString("requestDate");
        if (requestDate == null || !requestDate.matches("[0-9]{8}")) throw new ApiException(ExceptionMessage.INVALID_PARAMETER, "requestDate는 yyyyMMdd 형식이어야 합니다.");
        JobParametersBuilder builder = new JobParametersBuilder().addString("requestDate", requestDate);
        String baseDirectory = params.getString("baseDirectory");
        if (!baseDirectory.isBlank()) builder.addString("baseDirectory", baseDirectory);
        String importRun = params.getString("importRun");
        if (!importRun.isBlank()) builder.addString("importRun", importRun);
        return jobOperator.start(linkageJob, builder.toJobParameters()).getId();
    }

    @Operation(summary = "ASDClient 다운로드 요청", description = "주소자료 다운로드와 압축 해제 후 자료 기준일별 연계 배치를 시작합니다.")
    @PostMapping("/download")
    public StzMap download(@Parameter(description = "dataCode가 비어 있으면 tb_road_assets의 전체 자료 코드를 각 date_type과 요청 기간으로 다운로드하고 배치를 실행합니다.") @RequestBody(required = false) RoadAssetParam params,
            @Parameter(description = "전체자료 재적재 후 변동분을 다시 반영할 때 사용하는 실행 구분값") @RequestParam(required = false) String importRun) {
        return addressLinkageService.download(params, importRun);
    }
    
    @Operation(summary = "업체 정보 API", description = "공공데이터 포털 업체(음식점) API 호출 후 디비 적재")
    @PostMapping("/data/resturant")
    public String addRestaurant() {
        int result = restaurantSyncService.importRestaurant();
        return "데이터" + result + "건이 업데이트 되었습니다";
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

    @Operation(
        summary = "배치 중단 요청", description = """
                실행 ID에 해당하는 배치에 중단을 요청합니다.
                응답은 중단 요청 접수 결과이며, 즉시 중단 완료를 의미하지 않습니다.
                실제 중단 완료 여부는 배치 실행 상태가 STOPPED인지 확인해야 합니다.
                """
    )
    @PostMapping("/jobs/{executionId}/stop")
    public StzMap stopJob(@PathVariable long executionId) {
        JobExecution execution = jobRepository.getJobExecution(executionId);
    
        if (execution == null) {
            throw new ApiException(ExceptionMessage.NOT_FOUND, "배치 실행 정보를 찾을 수 없습니다.");
        }
    
        try {
            boolean accepted = jobOperator.stop(execution);
    
            StzMap data = new StzMap();
            data.put("executionId", executionId);
            data.put("stopRequested", accepted);
            return data;
        } catch (JobExecutionNotRunningException e) {
            throw new ApiException(ExceptionMessage.CONFLICT, "실행 중인 배치가 아닙니다.");
        }
    }
}
