package tz.com.jotStakeholder.jotStakeHolderService.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = LocalDateTimeValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidDateTime {

    String message() default "Invalid datetime format";

    String regexp() default "yyyy-MM-dd'T'HH:mm:ss[.SSS]";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}