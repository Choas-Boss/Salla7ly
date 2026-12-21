package com.salla7ly.gui.api;

public class ApiException extends Exception {
    private final int status;

    public ApiException(String message) {
        this(0, message);
    }

    public ApiException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int getStatus() { return status; }
}