package com.petmily.domain.family.exception;

import com.petmily.global.exception.BaseErrorCode;
import org.springframework.http.HttpStatus;

public enum FamilyErrorCode implements BaseErrorCode {
    NOT_A_MEMBER(HttpStatus.FORBIDDEN, "FAMILY403_1", "가족 구성원이 아닙니다."),
    FAMILY_NOT_FOUND(HttpStatus.NOT_FOUND, "FAMILY404_1", "존재하지 않는 가족입니다."),
    MEMBERSHIP_UNAVAILABLE(HttpStatus.NOT_IMPLEMENTED, "FAMILY501_1", "가족 구성원 조회가 아직 구현되지 않았습니다.");

    private final HttpStatus status;
    private final String code;
    private final String message;

    FamilyErrorCode(HttpStatus status, String code, String message) {
        this.status = status;
        this.code = code;
        this.message = message;
    }

    @Override public HttpStatus getStatus() { return status; }
    @Override public String getCode() { return code; }
    @Override public String getMessage() { return message; }
}
