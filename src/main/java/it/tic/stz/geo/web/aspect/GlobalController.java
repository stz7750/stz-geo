/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.web.aspect
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 10. 14.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * - 전역 응답 봉투패턴 적용 컨트롤러
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/10/14 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
package it.tic.stz.geo.web.aspect;


import it.tic.stz.geo.web.dto.response.ApiResponse;
import it.tic.stz.geo.web.exception.ApiException;
import it.tic.stz.geo.web.exception.ExceptionMessage;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.Nullable;
import org.springframework.core.MethodParameter;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import java.util.List;

@RestControllerAdvice
public class GlobalController implements ResponseBodyAdvice<Object> {
    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        String packageName = returnType.getContainingClass().getPackageName();
        return packageName.equals("it.tic.stz.geo.web.controller");
    }

    @Override
    public @Nullable Object beforeBodyWrite(@Nullable Object body, MethodParameter returnType,
            MediaType selectedContentType, Class<? extends HttpMessageConverter<?>> selectedConverterType,
            ServerHttpRequest request, ServerHttpResponse response) {
        
        if (body instanceof String) {
            return body;
        }
        
        if (body instanceof Resource || body instanceof byte[]) {
            return body;
        }
        
        if (body instanceof ApiResponse<?>) {
            return body;
        }
        
        if (body == null) {
            return ApiResponse.success(null, ExceptionMessage.EMPTY_DATA.getMessage());
        }
        
        if (body instanceof List) {
            List<?> list = (List<?>) body;
            
            if (list.isEmpty()) {
                return ApiResponse.success(null, ExceptionMessage.EMPTY_DATA.getMessage());
            } else {
                return ApiResponse.success(list, ExceptionMessage.SELECT_DATA.getMessage());
            }
        }
        
        return ApiResponse.success(body, ExceptionMessage.SUCCESS.getMessage());
    }

    @ExceptionHandler(ApiException.class)
    public ApiResponse<Void> handleException(ApiException exception, HttpServletResponse response) {
        response.setStatus(exception.getCode());
        return ApiResponse.error(exception.getCode(), exception.getMessage());
    }

    @ExceptionHandler({MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class})
    public ApiResponse<Void> handleRequestParameterException(Exception exception, HttpServletResponse response) {
        response.setStatus(ExceptionMessage.INVALID_PARAMETER.getCode());
        return ApiResponse.error(ExceptionMessage.INVALID_PARAMETER.getCode(), ExceptionMessage.INVALID_PARAMETER.getMessage());
    }
}
