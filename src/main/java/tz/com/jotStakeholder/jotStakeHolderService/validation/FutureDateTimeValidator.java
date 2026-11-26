package tz.com.jotStakeholder.jotStakeHolderService.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Slf4j
@Component
public class FutureDateTimeValidator implements ConstraintValidator<FutureDateTime, String> {

    private DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss[.SSS]");
    private final DateTimeFormatter FORMATTER_WITHOUT_T = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss[.SSS]");
    private boolean isFuture;

    @Override
    public void initialize(FutureDateTime annotation) {
        String regexp = annotation.regexp();
        this.FORMATTER = regexp != null ? DateTimeFormatter.ofPattern(regexp) : FORMATTER;
        this.isFuture = annotation.isFuture();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        LocalDateTime ldt = null;
        if (value == null || value.isBlank())
            return true;
        try {
            ldt = LocalDateTime.parse(value, FORMATTER);

            if (isFuture) {
                return ldt.isAfter(LocalDateTime.now());
            } else {
                return ldt.isBefore(LocalDateTime.now());
            }
        } catch (DateTimeParseException e) {
            try {
                ldt = LocalDateTime.parse(value, FORMATTER_WITHOUT_T);
                return ldt.isBefore(LocalDateTime.now());
            } catch (Exception ignored) {
            }
            log.error("Failed to parse to date time {} due to exception: {}", value, e.getMessage(), e);
            return false;
        }
    }

    private void setCustomMessage(ConstraintValidatorContext context, String message) {
        context.disableDefaultConstraintViolation(); // Disable the default annotation message
        context.buildConstraintViolationWithTemplate(message) // Set your conditional message
                .addConstraintViolation();
    }
}