package tz.com.jotStakeholder.jotStakeHolderService.config.validationsFiles.annotations;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import tz.com.jotStakeholder.jotStakeHolderService.config.validationsFiles.validators.StrongPasswordValidator;

import java.lang.annotation.*;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = StrongPasswordValidator.class)
@Documented
public @interface StrongPassword {

    String message() default
            "Password must contain uppercase, lowercase, number and special character";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    int min() default 8;
}
