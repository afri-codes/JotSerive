package tz.com.jotStakeholder.jotStakeHolderService.config.validationsFiles.validators;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import tz.com.jotStakeholder.jotStakeHolderService.config.validationsFiles.annotations.StrongPassword;

import java.util.regex.Pattern;

public class StrongPasswordValidator
        implements ConstraintValidator<StrongPassword, String> {

    private int min;

    @Override
    public void initialize(StrongPassword annotation) {
        this.min = annotation.min();
    }

    @Override
    public boolean isValid(
            String value,
            ConstraintValidatorContext context
    ) {

        if (value == null) {
            return false;
        }

        String regex =
                "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{"
                        + min
                        + ",}$";

        return Pattern.matches(regex, value);
    }
}
