package com.backend.core.gateway.infrastructure.responses;

public class ErrorResponse {
    
    private int statusCode;
    private String error;
    public ErrorResponse() {
    }
    public int getStatusCode() {
        return statusCode;
    }
    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }
    public String getError() {
        return error;
    }
    public void setError(String error) {
        this.error = error;
    }

    

}
