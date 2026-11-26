package tz.com.jotStakeholder.jotStakeHolderService.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Component
public class LocalDateTimeValidator implements ConstraintValidator<ValidDateTime, String> {

    private DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss[.SSS]");
    private final DateTimeFormatter FORMATTER_WITHOUT_T = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss[.SSS]");

    @Override
    public void initialize(ValidDateTime annotation) {
        String regexp = annotation.regexp();
        this.FORMATTER = regexp != null ? DateTimeFormatter.ofPattern(regexp) : FORMATTER;
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank())
            return true;
        try {
            LocalDateTime.parse(value, FORMATTER);
            return true;
        } catch (DateTimeParseException e) {
            try {
                LocalDateTime.parse(value, FORMATTER_WITHOUT_T);
                return true;
            } catch (Exception ignored) {
            }
            System.out.println("LocalDateTimeValidator: " + value);
            return false;
        }
    }
}