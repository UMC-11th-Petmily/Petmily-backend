package com.petmily.global.exception;

import com.petmily.global.response.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        for (var error : CommonErrorCode.values()) {
            if (error.getStatus().value() == status.value()) {
                return super.handleExceptionInternal(ex, ApiResponse.onFailure(error), headers, status, request);
            }
        }
        var failure = ApiResponse.onFailure("COMMON" + status.value() + "_1", "요청을 처리할 수 없습니다.");
        return super.handleExceptionInternal(ex, failure, headers, status, request);
    }

    @ExceptionHandler(BusinessException.class)
    ResponseEntity<ApiResponse<Void>> business(BusinessException ex) {
        var error = ex.getErrorCode();
        return ResponseEntity.status(error.getStatus()).body(ApiResponse.onFailure(error));
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiResponse<Void>> unexpected(Exception ex) {
        log.error("Unhandled request exception", ex);
        return ResponseEntity.internalServerError().body(ApiResponse.onFailure(CommonErrorCode.INTERNAL_ERROR));
    }
}
