package tz.com.jotStakeholder.jotStakeHolderService.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = {FutureDateValidator.class, FutureDateLocalDateValidator.class})
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface FutureDate {

    String message() default "Date can not be in the future";

    String regexp() default "yyyy-MM-dd";

    boolean isFuture();

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}