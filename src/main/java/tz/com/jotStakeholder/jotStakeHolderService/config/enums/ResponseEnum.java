package tz.com.jotStakeholder.jotStakeHolderService.config.enums;


public enum ResponseEnum {
    FAILED(false, 5000, "Request failed", 500),
    SUCCESS(true, 5001, "Success", 200),
    VALIDATION_ERROR(false, 5002, "Validation Error", 400),
    AUTH_ERROR(false,5003,"Authentication failed",401),
    NO_RECORD(false,5004,"Record not found", 404),
    NOT_FOUND(false,5005,"Record not found", 404),
    FORBIDDEN(false,5006,"You are not allowed to access this resource", 403),
    FAILURE(false,5007,"Process failed",401);

    private final boolean success;
    private final int statusCode;
    private final String statusMessage;
    private final int httpStatus;

    ResponseEnum(boolean success, int statusCode, String statusMessage, int httpStatus) {
        this.success = success;
        this.statusCode = statusCode;
        this.statusMessage = statusMessage;
        this.httpStatus = httpStatus;
    }

    public boolean isSuccess() {
        return success;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public int getHttpStatus() {
        return httpStatus;
    }
}
