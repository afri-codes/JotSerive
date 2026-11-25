package tz.com.jotStakeholder.jotStakeHolderService.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.stereotype.Component;
import tz.com.jotStakeholder.jotStakeHolderService.enums.IDType;

@Component
public class IdNumberValidator implements ConstraintValidator<ValidIdNumber, Object> {

    private String idTypeField;
    private String idNumberField;

    @Override
    public void initialize(ValidIdNumber annotation) {
        this.idTypeField = annotation.idTypeField();
        this.idNumberField = annotation.idNumberField();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) return true;

        BeanWrapper wrapper = new BeanWrapperImpl(value);
        IDType type = (IDType) wrapper.getPropertyValue(idTypeField);
        String number = (String) wrapper.getPropertyValue(idNumberField);

        // Let @NotNull / @NotBlank on the fields handle presence
        if (type == null || number == null) return true;

        String message = "Invalid idNumber";
        boolean isValid = true;
        if(type.equals(IDType.NIN) && number.length() != 20) {
            message = "NIN must contain 20 characters only";
            isValid = false;
        }

        if (isValid) {
            return true;
        }

        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(idNumberField)
                .addConstraintViolation();
        return false;
    }
}