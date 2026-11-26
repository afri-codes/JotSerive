package tz.com.jotStakeholder.jotStakeHolderService.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Validates {@link FutureDateTime} on {@link LocalDateTime} fields. The
 * String-based {@link FutureDateTimeValidator} cannot be applied to typed
 * date-time fields, so this companion validator handles them directly.
 */
@Component
public class FutureDateTimeLocalDateTimeValidator implements ConstraintValidator<FutureDateTime, LocalDateTime> {

    private boolean isFuture;

    @Override
    public void initialize(FutureDateTime annotation) {
        this.isFuture = annotation.isFuture();
    }

    @Override
    public boolean isValid(LocalDateTime value, ConstraintValidatorContext context) {
        if (value == null)
            return true;
        return isFuture ? value.isAfter(LocalDateTime.now()) : value.isBefore(LocalDateTime.now());
    }
}
