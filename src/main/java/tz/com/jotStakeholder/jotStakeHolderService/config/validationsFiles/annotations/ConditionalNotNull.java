package tz.com.jotStakeholder.jotStakeHolderService.config.validationsFiles.annotations;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import tz.com.jotStakeholder.jotStakeHolderService.config.validationsFiles.validators.ConditionalNotNullValidator;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ConditionalNotNullValidator.class)
@Documented
public @interface ConditionalNotNull {

    String message() default "Conditional field is required";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    String fieldName();

    String dependsOn();

    String dependsOnValue();
}
