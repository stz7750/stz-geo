package it.tic.stz.geo.web.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import it.tic.stz.geo.web.exception.ExceptionMessage;

/**
 * API 공통 응답 봉투.
 *
 * @param code ExceptionMessage에 정의된 결과 코드
 * @param data 응답 데이터. 데이터가 없거나 실패한 경우 null
 * @param message 결과 설명
 * @param <T> 응답 데이터 타입
 */
@JsonInclude(JsonInclude.Include.ALWAYS)
public record ApiResponse<T>(int code, T data, String message) {

    public static <T> ApiResponse<T> success(T data) {
        return success(data, ExceptionMessage.SUCCESS.getMessage());
    }

    public static <T> ApiResponse<T> success(T data, String message) {
        return new ApiResponse<>(ExceptionMessage.SUCCESS.getCode(), data, message);
    }

    public static <T> ApiResponse<T> of(ExceptionMessage result, T data) {
        return new ApiResponse<>(result.getCode(), data, result.getMessage());
    }

    public static ApiResponse<Void> error(int code, String message) {
        return new ApiResponse<>(code, null, message);
    }
}
