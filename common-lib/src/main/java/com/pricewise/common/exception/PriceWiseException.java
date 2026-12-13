package com.pricewise.common.exception;

import lombok.Getter;

@Getter
public class PriceWiseException extends RuntimeException {
    private final int status;
    private final String errorCode;

    public PriceWiseException(String message, int status, String errorCode) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }
}
