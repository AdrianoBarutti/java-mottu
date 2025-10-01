package com.mottu.app.exceptions;


public class ResourceCategoryHasActiveVehicleException extends RuntimeException {
    public ResourceCategoryHasActiveVehicleException(String message) {
        super(message);
    }
}