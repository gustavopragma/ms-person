package com.onclass.ms_person.domain.exception;

public enum ErrorCode {
    INTERNAL_SERVER_ERROR("SE001", "Unexpected internal server error", 500),
    VALIDATION_ERROR("SE_002", "Validation error", 400),
    MAX_BOOTCAMPS_EXCEEDED("SE003", "Number of bootcamps is grater than 5", 400),
    DUPLICATE_BOOTCAMPS("SE004", "Bootcamps ids are duplicated", 400),
    BOOTCAMP_DATES_OVERLAP("SE005", "Bootcamps date are overlap", 400),
    BOOTCAMP_SERVICE_UNAVAILABLE("SE006", "Bootcamp service is currently unavailable", 503),
    GET_BOOTCAMPS_BY_ID_ERROR("SE007", "Error obtaining bootcamps in bootcamp service", 503),
    BOOTCAMP_NOT_FOUND("SE008", "Some of the bootcamps id does not exists", 404);


    private final String code;
    private final String message;
    private final int statusCode;

    ErrorCode(String code, String message, int statusCode) {
        this.code = code;
        this.message = message;
        this.statusCode = statusCode;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public int getStatusCode() {
        return statusCode;
    }
}