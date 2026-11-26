package tz.com.jotStakeholder.jotStakeHolderService.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ValidEnumValidator implements ConstraintValidator<ValidEnum, String> {

    private List<String> allowedValues;

    @Override
    public void initialize(ValidEnum annotation) {
        // Collect all enum names as a list of strings
        allowedValues = Arrays.stream(annotation.enumClass().getEnumConstants())
                .map(Enum::name)
                .collect(Collectors.toList());
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true; // Let @NotNull handle null validation if necessary
        }

        boolean isValid = allowedValues.contains(value.toUpperCase());

        if (!isValid) {
            // Disable the default static message
            context.disableDefaultConstraintViolation();

            // Build the dynamic message listing all valid options
            String dynamicMessage = String.format("Invalid value '%s'. Must be one of: %s", value, allowedValues);

            context.buildConstraintViolationWithTemplate(dynamicMessage)
                    .addConstraintViolation();
        }

        return isValid;
    }
}