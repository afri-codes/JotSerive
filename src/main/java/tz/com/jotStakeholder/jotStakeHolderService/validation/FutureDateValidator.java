package tz.com.jotStakeholder.jotStakeHolderService.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Slf4j
@Component
public class FutureDateValidator implements ConstraintValidator<FutureDate, String> {

    private DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private boolean isFuture;

    @Override
    public void initialize(FutureDate annotation) {
        String regexp = annotation.regexp();
        this.FORMATTER = regexp != null ? DateTimeFormatter.ofPattern(regexp) : FORMATTER;
        this.isFuture = annotation.isFuture();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank())
            return true;
        try {
            LocalDate localDate = LocalDate.parse(value, FORMATTER);

            if (isFuture) {
                return localDate.isAfter(LocalDate.now());
            } else {
                return localDate.isBefore(LocalDate.now());
            }
        } catch (DateTimeParseException e) {
            log.error("Failed to parse to date {} due to exception: {}", value, e.getMessage(), e);
            return false;
        }
    }
}