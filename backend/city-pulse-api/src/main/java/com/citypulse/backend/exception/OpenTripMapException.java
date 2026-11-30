package com.citypulse.backend.exception;

public class OpenTripMapException extends RuntimeException {
    private final int status;

    public OpenTripMapException(String message, int status) {
        super(message);
        this.status = status;
    }

    public int getStatus() { return status; }
}
