package com.pricewise.common.exception;

public class ResourceNotFoundException extends PriceWiseException {
    public ResourceNotFoundException(String message) {
        super(message, 404, "RESOURCE_NOT_FOUND");
    }
}
