package tz.com.jotStakeholder.jotStakeHolderService.config.validationsFiles.validators;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import tz.com.jotStakeholder.jotStakeHolderService.config.validationsFiles.annotations.EnumValue;

import java.util.Arrays;

public class EnumValueValidator
        implements ConstraintValidator<EnumValue, String> {

    private EnumValue annotation;

    @Override
    public void initialize(EnumValue annotation) {
        this.annotation = annotation;
    }

    @Override
    public boolean isValid(
            String value,
            ConstraintValidatorContext context
    ) {

        if (value == null) {
            return true;
        }

        return Arrays.stream(annotation.enumClass().getEnumConstants())
                .anyMatch(e -> e.name().equalsIgnoreCase(value));
    }
}
