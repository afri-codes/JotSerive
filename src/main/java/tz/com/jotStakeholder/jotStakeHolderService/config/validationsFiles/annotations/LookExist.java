package tz.com.jotStakeholder.jotStakeHolderService.config.validationsFiles.annotations;


import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import tz.com.jotStakeholder.jotStakeHolderService.config.validationsFiles.validators.LookExistValidator;

import java.lang.annotation.*;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = LookExistValidator.class)
@Documented
public @interface LookExist {

    String message() default "Referenced record does not exist";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    Class<?> entity();

    String fieldName() default "id";

    boolean allowNull() default false;
}