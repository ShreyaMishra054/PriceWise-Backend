package com.pricewise.common.exception;

public class BadRequestException extends PriceWiseException {
    public BadRequestException(String message) {
        super(message, 400, "BAD_REQUEST");
    }
}
