package tz.com.jotStakeholder.jotStakeHolderService.config.validationsFiles.validators;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import tz.com.jotStakeholder.jotStakeHolderService.config.validationsFiles.annotations.ConditionalNotNull;
import tz.com.jotStakeholder.jotStakeHolderService.config.validationsFiles.util.ReflectionUtil;

public class ConditionalNotNullValidator
        implements ConstraintValidator<ConditionalNotNull, Object> {

    private String fieldName;
    private String dependsOn;
    private String dependsOnValue;

    @Override
    public void initialize(ConditionalNotNull annotation) {
        this.fieldName = annotation.fieldName();
        this.dependsOn = annotation.dependsOn();
        this.dependsOnValue = annotation.dependsOnValue();
    }

    @Override
    public boolean isValid(
            Object value,
            ConstraintValidatorContext context
    ) {

        Object dependentValue =
                ReflectionUtil.getFieldValue(value, dependsOn);

        Object actualValue =
                ReflectionUtil.getFieldValue(value, fieldName);

        if (
                dependentValue != null
                        && dependentValue.toString()
                        .equals(dependsOnValue)
        ) {
            return actualValue != null;
        }

        return true;
    }
}
