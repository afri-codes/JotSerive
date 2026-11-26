package tz.com.jotStakeholder.jotStakeHolderService.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = IdNumberValidator.class)
@Documented
public @interface ValidIdNumber {
    String message() default "Invalid ID number for the given ID type";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
    String idTypeField() default "idType";
    String idNumberField() default "idNumber";
}