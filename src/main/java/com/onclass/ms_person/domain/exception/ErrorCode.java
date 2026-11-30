package com.onclass.ms_person.domain.exception;

public enum ErrorCode {
    INTERNAL_SERVER_ERROR("SE001", "Unexpected internal server error"),
    VALIDATION_ERROR("SE_002", "Validation error"),
    MAX_BOOTCAMPS_EXCEEDED("SE003", "Number of bootcamps is grater than 5"),
    DUPLICATE_BOOTCAMPS("SE004", "Bootcamps ids are duplicated"),
    BOOTCAMP_DATES_OVERLAP("SE005", "Bootcamps date are overlap"),
    BOOTCAMP_SERVICE_UNAVAILABLE("SE006", "Bootcamp service is currently unavailable"),
    GET_BOOTCAMPS_BY_ID_ERROR("SE007", "Error obtaining bootcamps in bootcamp service"),
    BOOTCAMP_NOT_FOUND("SE008", "Some of the bootcamps id does not exists");


    private final String code;
    private final String message;

    ErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}