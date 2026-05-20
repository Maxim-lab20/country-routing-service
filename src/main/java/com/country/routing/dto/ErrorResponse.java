package com.country.routing.dto;

import java.time.LocalDateTime;

public class ErrorResponse {

    private String timestamp;
    private String error;
    private String code;

    public ErrorResponse(String error, String code) {
        this.timestamp = LocalDateTime.now().toString();
        this.error = error;
        this.code = code;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
