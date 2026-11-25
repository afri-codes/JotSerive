package tz.com.jotStakeholder.jotStakeHolderService.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.stereotype.Component;

@Component
public class RequiredWhenPresentValidator implements ConstraintValidator<RequiredWhenPresent, Object> {

    private String ifField;
    private String[] requiredFields;
    private String message;

    @Override
    public void initialize(RequiredWhenPresent annotation) {
        this.ifField = annotation.ifField();
        this.requiredFields = annotation.requiredFields();
        this.message = annotation.message();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) return true;

        BeanWrapper wrapper = new BeanWrapperImpl(value);
        Object trigger = wrapper.getPropertyValue(ifField);

        // The requirement fires only when the trigger field is present (not null/blank).
        if (ConditionalRequiredSupport.isBlank(trigger)) return true;

        return ConditionalRequiredSupport.validateRequiredFields(wrapper, requiredFields, message, context);
    }
}
