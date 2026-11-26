package tz.com.jotStakeholder.jotStakeHolderService.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Validates {@link FutureDate} on {@link LocalDate} fields. The String-based
 * {@link FutureDateValidator} cannot be applied to typed date fields, so this
 * companion validator handles them directly (no parsing required).
 */
@Component
public class FutureDateLocalDateValidator implements ConstraintValidator<FutureDate, LocalDate> {

    private boolean isFuture;

    @Override
    public void initialize(FutureDate annotation) {
        this.isFuture = annotation.isFuture();
    }

    @Override
    public boolean isValid(LocalDate value, ConstraintValidatorContext context) {
        if (value == null)
            return true;
        return isFuture ? value.isAfter(LocalDate.now()) : value.isBefore(LocalDate.now());
    }
}
