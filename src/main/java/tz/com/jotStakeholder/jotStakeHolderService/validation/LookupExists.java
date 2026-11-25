package tz.com.jotStakeholder.jotStakeHolderService.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = LookupDataValidation.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface LookupExists {

    String message() default "Lookup data not found";

    Class<?> entity();

    String attribute() default "code";

    String anotherAttribute() default "";

    boolean useDbOnly() default false;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}