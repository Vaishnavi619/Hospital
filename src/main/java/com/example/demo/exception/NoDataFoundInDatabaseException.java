package com.example.demo.exception;

public class NoDataFoundInDatabaseException extends RuntimeException {

    private final String message;

    public NoDataFoundInDatabaseException(String message) {
        super(message);
        this.message = message;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
