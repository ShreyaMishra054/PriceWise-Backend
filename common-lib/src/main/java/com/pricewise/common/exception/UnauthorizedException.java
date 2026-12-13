package com.pricewise.common.exception;

public class UnauthorizedException extends PriceWiseException {
    public UnauthorizedException(String message) {
        super(message, 401, "UNAUTHORIZED");
    }
}
