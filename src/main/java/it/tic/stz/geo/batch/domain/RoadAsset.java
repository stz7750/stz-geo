package it.tic.stz.geo.batch.domain;

import io.swagger.v3.oas.annotations.media.Schema;

public record RoadAsset(String dataCode, String dataName, String dateType) {
    
    @Schema(description = "주소자료 연계 요청. 빈 본문 또는 dataCode 생략 시 활성 자료 코드 전체를 요청합니다.")
    public record RoadAssetParam(
            @Schema(description = "자료 코드. tb_road_assets의 활성 코드만 대상", example = "300001") String dataCode,
            @Schema(description = "현재 요청에서 사용하지 않으며 tb_road_assets.date_type을 사용합니다.", deprecated = true) String dataType,
            @Schema(description = "요청 시작일 yyyyMMdd. 생략 시 ADS 수신 이력 기준", example = "20261012") String fromDate,
            @Schema(description = "요청 종료일 yyyyMMdd. 생략 시 ADS 수신 이력 기준", example = "20261012") String toDate) {}
}
