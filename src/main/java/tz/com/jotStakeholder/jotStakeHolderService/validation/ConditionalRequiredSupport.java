package tz.com.jotStakeholder.jotStakeHolderService.validation;

import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.BeanWrapper;

/**
 * Shared logic for the conditional-required constraints ({@link RequiredWhenPresent} and
 * {@link RequiredWhenAbsent}): once a trigger has fired, every dependent field must be
 * non-null (and non-blank for Strings), with a violation reported against each offender.
 */
final class ConditionalRequiredSupport {

    private ConditionalRequiredSupport() {
    }

    /**
     * Verifies that every field in {@code requiredFields} is present on the bean, registering
     * a constraint violation against each missing field.
     *
     * @return {@code true} when all required fields are present
     */
    static boolean validateRequiredFields(BeanWrapper wrapper, String[] requiredFields,
                                          String message, ConstraintValidatorContext context) {
        boolean valid = true;
        context.disableDefaultConstraintViolation();
        for (String requiredField : requiredFields) {
            if (isBlank(wrapper.getPropertyValue(requiredField))) {
                valid = false;
                context.buildConstraintViolationWithTemplate(message)
                        .addPropertyNode(requiredField)
                        .addConstraintViolation();
            }
        }
        return valid;
    }

    static boolean isBlank(Object value) {
        if (value == null) return true;
        return value instanceof CharSequence && value.toString().trim().isEmpty();
    }
}
