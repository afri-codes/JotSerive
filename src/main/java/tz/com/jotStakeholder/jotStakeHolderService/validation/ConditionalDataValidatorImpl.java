package tz.com.jotStakeholder.jotStakeHolderService.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class ConditionalDataValidatorImpl implements ConstraintValidator<ConditionalDataValidator, Object> {

    private String ifField;
    private String[] ifValues;
    private String[] requiredFields;
    private String message;

    @Override
    public void initialize(ConditionalDataValidator annotation) {
        this.ifField = annotation.ifField();
        this.ifValues = annotation.ifValues();
        this.requiredFields = annotation.requiredFields();
        this.message = annotation.message();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) return true;

        BeanWrapper wrapper = new BeanWrapperImpl(value);
        Object trigger = wrapper.getPropertyValue(ifField);

        if (!isTriggered(trigger)) return true;

        return ConditionalRequiredSupport.validateRequiredFields(wrapper, requiredFields, message, context);
    }

    /** The requirement fires when {@code ifField} is present and, if configured, matches one of {@code ifValues}. */
    private boolean isTriggered(Object trigger) {
        if (ConditionalRequiredSupport.isBlank(trigger)) return false;
        if (ifValues == null || ifValues.length == 0) return true;
        return Arrays.stream(ifValues).anyMatch(v -> v != null && v.equalsIgnoreCase(trigger.toString()));
    }
}
