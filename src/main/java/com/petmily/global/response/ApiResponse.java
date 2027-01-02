package com.petmily.global.response;

import com.petmily.global.exception.BaseErrorCode;

public record ApiResponse<T>(boolean isSuccess, String code, String message, T result) {
    public static <T> ApiResponse<T> onSuccess(T result) {
        return new ApiResponse<>(true, "COMMON200", "성공입니다.", result);
    }

    public static ApiResponse<Void> onFailure(BaseErrorCode error) {
        return onFailure(error.getCode(), error.getMessage());
    }

    public static ApiResponse<Void> onFailure(String code, String message) {
        return new ApiResponse<>(false, code, message, null);
    }
}
