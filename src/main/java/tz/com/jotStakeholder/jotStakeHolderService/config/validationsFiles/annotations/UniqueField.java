package tz.com.jotStakeholder.jotStakeHolderService.config.validationsFiles.annotations;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import tz.com.jotStakeholder.jotStakeHolderService.config.validationsFiles.validators.UniqueFieldValidator;

import java.lang.annotation.*;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = UniqueFieldValidator.class)
@Documented
public @interface UniqueField {

    String message() default "Value already exists";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    Class<?> entity();

    String fieldName();
}
