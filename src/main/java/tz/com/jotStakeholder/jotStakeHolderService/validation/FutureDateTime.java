package tz.com.jotStakeholder.jotStakeHolderService.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = {FutureDateTimeValidator.class, FutureDateTimeLocalDateTimeValidator.class})
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface FutureDateTime {

    boolean isFuture();

    String message() default "Date time can not be in the future";

    String regexp() default "yyyy-MM-dd'T'HH:mm:ss[.SSS]";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}