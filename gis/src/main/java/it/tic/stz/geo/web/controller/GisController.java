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
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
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
                description = "주소 검색 및 주소자료 적재 API. JSON 응답은 code, data, message로 구성되며 상태 확인·음식점 적재 API는 문자열을 반환합니다. 파일 경로는 서버 컨테이너 내부 경로입니다.",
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
    @ApiResponse(responseCode = "200", description = "서버 응답 확인", content = @Content(mediaType = "text/plain", schema = @Schema(type = "string"), examples = @ExampleObject(value = "Welcome My Service")))
    @GetMapping("status")
    public String getServerStatus() {
        return "Welcome My Service";
    }
    
    @Operation(summary = "주소 검색", description = "도로명주소 부분 검색입니다. 저장된 주소와 검색어의 공백·탭·줄바꿈을 제거하여 비교합니다. 페이지는 1부터 시작하며 결과가 없으면 HTTP 200과 data: null, message: EMPTY_DATA를 반환합니다. lon은 경도, lat은 위도이며 EPSG:4326 좌표입니다. 도형이 없으면 좌표는 null일 수 있습니다.")
    @ApiResponse(responseCode = "200", description = "주소 검색 결과", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"), examples = {@ExampleObject(name = "검색 성공", value = "{\"code\":200,\"data\":[{\"roadAddr\":\"서울특별시 강동구 천중로42길 68\",\"roadAddrEn\":\"68, Cheonjung-ro 42-gil, Gangdong-gu, Seoul, Republic of Korea\",\"jibun\":\"서울특별시 강동구 길동 387-4\",\"postalCode\":\"05353\",\"buildingNm\":\"다성 이즈빌\",\"localBuildingNm\":\"다성이즈빌\",\"addressId\":\"11740105417235000006800000\",\"lon\":127.13839722829965,\"lat\":37.5381483214695}],\"message\":\"SELECT_DATA\"}"), @ExampleObject(name = "검색 결과 없음", value = "{\"code\":200,\"data\":null,\"message\":\"EMPTY_DATA\"}")}))
    @ApiResponse(responseCode = "400", description = "검색어 누락·공백 또는 잘못된 페이지/건수", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"), examples = {@ExampleObject(name = "잘못된 요청", value = "{\"code\":400,\"data\":null,\"message\":\"검색어를 입력해주세요.\"}")}))
    @GetMapping("/address")
    public List<StzMap> getAddr(@Parameter(description = "도로명주소 검색어. 공백 유무와 관계없이 검색하며 빈 검색어는 허용하지 않습니다.", required = true, example = "강동구 천중로 42길 68") @RequestParam String search,
        @Parameter(description = "페이지 번호 (1부터 시작)", schema = @Schema(minimum = "1", defaultValue = "1"), example = "1") @RequestParam(defaultValue = "1") int page,
        @Parameter(description = "페이지당 조회 건수", schema = @Schema(minimum = "1", defaultValue = "20"), example = "20") @RequestParam(defaultValue = "20") int size) {
        return addrService.getAddr(search, page, size);
    }
    
    @Deprecated
    @Operation(summary = "기존 GEO SHP 적재", description = "기존 geoJob을 실행합니다. 도로명주소 전자지도 적재는 /geo/road/update를 사용하세요.", deprecated = true)
    @ApiResponse(responseCode = "200", description = "배치 시작 요청 결과. data는 실행 ID", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"), examples = {@ExampleObject(name = "실행 ID", value = "{\"code\":200,\"data\":123,\"message\":\"SUCCESS\"}")}))
    @PostMapping("/update")
    public Long geoBatchRun(@Parameter(description = "baseDirectory: 기본 디렉터리, requestDate: yyyyMMdd 형식의 날짜", required = true) @Schema(type = "object", example = "{\"baseDirectory\":\"/Volumes/Public\",\"requestDate\":\"20261008\"}") @RequestBody StzMap params) throws JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        String baseDirectory = params.getString("baseDirectory");
        String requestDate = params.getString("requestDate");
        JobParameters jp = new JobParametersBuilder()
                .addString("baseDirectory", baseDirectory)
                .addString("requestDate", requestDate)
                .toJobParameters();
        JobExecution start = jobOperator.start(geoJob, jp);
        return start.getId();
    }
    
    @Operation(summary = "지역별 전자지도 SHP 적재", description = "baseDirectory/requestDate 아래 시도별 디렉터리의 SHP를 roadMapJob으로 적재합니다. 반환 data는 배치 실행 ID이며 적재 완료를 보장하지 않습니다.")
    @ApiResponse(responseCode = "200", description = "배치 시작 요청 결과. data는 실행 ID", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"), examples = {@ExampleObject(name = "실행 ID", value = "{\"code\":200,\"data\":123,\"message\":\"SUCCESS\"}")}))
    @PostMapping("/road/update")
    public Long roadMapBatchRun(@Parameter(description = "baseDirectory: 기본 디렉터리, requestDate: yyyyMMdd 형식의 날짜", required = true) @Schema(type = "object", example = "{\"baseDirectory\":\"/Volumes/Public\",\"requestDate\":\"20261008\"}") @RequestBody StzMap params) throws JobInstanceAlreadyCompleteException, InvalidJobParametersException, JobExecutionAlreadyRunningException, JobRestartException {
        String baseDirectory = params.getString("baseDirectory");
        String requestDate = params.getString("requestDate");
        JobParameters jp = new JobParametersBuilder()
                .addString("baseDirectory", baseDirectory)
                .addString("requestDate", requestDate)
                .toJobParameters();
        JobExecution start = jobOperator.start(roadMapJob, jp);
        return start.getId();
    }
    
    @Operation(summary = "수신 주소자료 적재", description = "이미 압축 해제된 SHP·TXT를 적재합니다. requestDate는 yyyyMMdd입니다. baseDirectory 생략 시 설정된 다운로드 경로/requestDate를 사용하며, 지정하면 해당 경로를 직접 읽습니다. importRun은 새 JobInstance를 구분하는 선택값입니다. 동일 파라미터로 완료된 실행은 다시 시작할 수 없습니다. 반환 data는 배치 실행 ID입니다.")
    @ApiResponse(responseCode = "200", description = "배치 시작 요청 결과. data는 실행 ID", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"), examples = {@ExampleObject(name = "실행 ID", value = "{\"code\":200,\"data\":123,\"message\":\"SUCCESS\"}")}))
    @ApiResponse(responseCode = "400", description = "자료 기준일 형식 오류", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"), examples = {@ExampleObject(name = "날짜 오류", value = "{\"code\":400,\"data\":null,\"message\":\"requestDate는 yyyyMMdd 형식이어야 합니다.\"}")}))
    @PostMapping("/linkage/import")
    public Long linkageImport(@Schema(type = "object", example = "{\"requestDate\":\"20261012\",\"baseDirectory\":\"/Volumes/Public/address-update/20261012\",\"importRun\":\"initial-01\"}") @RequestBody StzMap params) throws Exception {
        String requestDate = params.getString("requestDate");
        if (requestDate == null || !requestDate.matches("[0-9]{8}")) throw new ApiException(ExceptionMessage.INVALID_PARAMETER, "requestDate는 yyyyMMdd 형식이어야 합니다.");
        JobParametersBuilder builder = new JobParametersBuilder().addString("requestDate", requestDate);
        String baseDirectory = params.getString("baseDirectory");
        if (!baseDirectory.isBlank()) builder.addString("baseDirectory", baseDirectory);
        String importRun = params.getString("importRun");
        if (!importRun.isBlank()) builder.addString("importRun", importRun);
        return jobOperator.start(linkageJob, builder.toJobParameters()).getId();
    }

    @Operation(summary = "ADS 자료 다운로드 및 적재", description = "활성화된 자료 코드를 다운로드하고 압축 해제 후 기준일별 배치를 시작합니다. 본문 생략 또는 dataCode가 비어 있으면 활성 코드 전체를 처리합니다. 기간 생략 시 ADS 수신 이력을 기준으로 요청합니다. 성공 응답은 적재 완료를 보장하지 않으며 수신 파일이 없으면 requestDates는 빈 배열입니다.")
    @ApiResponse(responseCode = "200", description = "다운로드 및 배치 시작 결과", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"), examples = {@ExampleObject(name = "자료 수신", value = "{\"code\":200,\"data\":{\"status\":\"OK\",\"requestDates\":[\"20261012\"]},\"message\":\"SUCCESS\"}"), @ExampleObject(name = "수신 파일 없음", value = "{\"code\":200,\"data\":{\"status\":\"OK\",\"requestDates\":[]},\"message\":\"SUCCESS\"}")}))
    @ApiResponse(responseCode = "502", description = "ADS 자료 다운로드 실패", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"), examples = {@ExampleObject(name = "연계 실패", value = "{\"code\":502,\"data\":null,\"message\":\"주소자료 다운로드에 실패했습니다.\"}")}))
    @ApiResponse(responseCode = "500", description = "압축 해제 또는 배치 시작 등 내부 처리 실패", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"), examples = {@ExampleObject(name = "처리 실패", value = "{\"code\":500,\"data\":null,\"message\":\"주소자료 다운로드, 압축 해제 또는 배치 시작에 실패했습니다.\"}")}))
    @PostMapping("/download")
    public StzMap download(@Parameter(description = "dataCode가 비어 있으면 tb_road_assets의 활성 자료 코드를 각 date_type과 요청 기간으로 다운로드하고 배치를 실행합니다.") @RequestBody(required = false) RoadAssetParam params,
            @Parameter(description = "전체자료 재적재 후 변동분을 다시 반영할 때 사용하는 실행 구분값") @RequestParam(required = false) String importRun) {
        return addressLinkageService.download(params, importRun);
    }
    
    @Operation(summary = "업체 정보 API", description = "공공데이터 포털 업체(음식점) API 호출 후 디비 적재")
    @PostMapping("/data/resturant")
    public String addRestaurant() {
        int result = restaurantSyncService.importRestaurant();
        return "데이터" + result + "건이 업데이트 되었습니다";
    }
    
    @Operation(summary = "법정동 코드 적재 (요청 구조 정비 필요)", description = "현재 filePath와 type에 각각 RequestBody가 선언되어 있어 정상적인 JSON 객체 요청을 지원하지 않습니다. 요청 DTO 통합 후 사용해야 합니다.", deprecated = true)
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
    @ApiResponse(responseCode = "200", description = "중단 요청 결과. STOPPED 완료 여부는 별도 확인", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"), examples = {@ExampleObject(name = "중단 요청 접수", value = "{\"code\":200,\"data\":{\"executionId\":123,\"stopRequested\":true},\"message\":\"SUCCESS\"}")}))
    @ApiResponse(responseCode = "404", description = "존재하지 않는 실행 ID", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"), examples = {@ExampleObject(name = "실행 없음", value = "{\"code\":404,\"data\":null,\"message\":\"배치 실행 정보를 찾을 수 없습니다.\"}")}))
    @ApiResponse(responseCode = "409", description = "실행 중이 아닌 배치", content = @Content(mediaType = "application/json", schema = @Schema(type = "object"), examples = {@ExampleObject(name = "중단 불가", value = "{\"code\":409,\"data\":null,\"message\":\"실행 중인 배치가 아닙니다.\"}")}))
    @PostMapping("/jobs/{executionId}/stop")
    public StzMap stopJob(@Parameter(description = "배치 시작 API가 반환한 실행 ID (JobInstance ID가 아님)", required = true, example = "123") @PathVariable long executionId) {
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
