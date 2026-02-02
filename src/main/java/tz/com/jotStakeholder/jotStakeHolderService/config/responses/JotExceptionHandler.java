package tz.com.jotStakeholder.jotStakeHolderService.config.responses;


import com.fasterxml.jackson.databind.JsonMappingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;

import java.util.List;


@Slf4j
@ControllerAdvice
@RequiredArgsConstructor
public class JotExceptionHandler {
    private final ApiResponseUtil respUtil;



    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidationExceptions(BindException ex) {

        log.error("Validation errors occured - " + ex.getMessage(), ex);

        StringBuilder errorsBuilder = new StringBuilder("Validation errors: ");
        ex.getBindingResult().getAllErrors().forEach((error) -> {
//			String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();

            errorsBuilder.append(errorMessage).append(", ");

        });

        ex.printStackTrace();
        return respUtil.getResponse(null, null, errorsBuilder.toString(), ResponseEnum.VALIDATION_ERROR);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ApiResponseUtil.ApiResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        // Check if the root cause is related to enum deserialization
        Throwable cause = ex.getCause();
        if (cause instanceof JsonMappingException jsonEx) {
            List<JsonMappingException.Reference> path = jsonEx.getPath();
            if (!path.isEmpty()) {
                String fieldName = path.get(0).getFieldName();
                return respUtil.getResponse(null, null, "Invalid value provided for field '" + fieldName + "'", ResponseEnum.VALIDATION_ERROR);
            }
        }
        // Fallback response if it's a different type of error
        return respUtil.getResponse(null, null, ex.getLocalizedMessage(), ResponseEnum.VALIDATION_ERROR);
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGlobalException(Exception exception, WebRequest request) {

        log.error("Exception occurred from class {} ", exception.getClass().getName());


        try {
            Class<?> clazz = Class.forName("org.springframework.dao.DataIntegrityViolationException");
            log.error("Check the class 1 - " + clazz.getPackageName());
            if (clazz.isInstance(exception)) {
                String errorMessage = "Data integrity violation: " + getRootCause(exception).getMessage();
                return respUtil.getResponse(null, null, errorMessage, ResponseEnum.FAILED);
            }
        } catch (ClassNotFoundException e) {
            log.warn("DataIntegrityViolationException class not found", e);
        }
        try {

            Class<?> clazz = Class.forName("org.springframework.security.authentication.BadCredentialsException");
            log.error("Check the class 2 - " + clazz.getPackageName());
            if (clazz.isInstance(exception)) {
                String errorMessage = "Authentication error: " + getRootCause(exception).getMessage();
                return respUtil.getResponse(null, null, errorMessage, ResponseEnum.AUTH_ERROR);
            }
        } catch (ClassNotFoundException e) {
            log.warn("BadCredentialsException class not found", e);
        }
        try {

            Class<?> clazz = Class.forName("tz.go.jsc.securitylib.exceptions.AuthorizationException");
            log.error("Check the class 3 - " + clazz.getPackageName());
            if (clazz.isInstance(exception)) {
                String errorMessage = "Authorization error: " + getRootCause(exception).getMessage();
                return respUtil.getResponse(null, null, errorMessage, ResponseEnum.FORBIDDEN);
            }
        } catch (ClassNotFoundException e) {
            log.warn("BadCredentialsException class not found", e);
        }
        try {

            Class<?> clazz = Class.forName("org.springframework.dao.InvalidDataAccessResourceUsageException");
            log.error("Check the class 4 - " + clazz.getPackageName(),exception);
            if (clazz.isInstance(exception)) {
                String errorMessage = "Invalid Data Exception: " + getRootCause(exception).getMessage();
                return respUtil.getResponse(null, null, errorMessage, ResponseEnum.VALIDATION_ERROR);
            }
        } catch (ClassNotFoundException e) {
            log.warn("BadCredentialsException class not found", e);
        }

        return respUtil.getResponse(null, null, exception.getLocalizedMessage(), ResponseEnum.FAILED);
    }


    // Helper method to get the root cause of the exception
    private Throwable getRootCause(Throwable throwable) {
        Throwable cause;
        while ((cause = throwable.getCause()) != null && throwable != cause) {
            throwable = cause;
        }
        return throwable;
    }

    @ExceptionHandler(JotException.class)
    public ResponseEntity<?> handleException(JotException exception, WebRequest request) {
        log.error("JSC Exception occurred - " + exception.getMessage(), exception);
        return respUtil.getResponse(null, null, exception.getMessage(), exception.getRespEnum());
    }
}
