package tz.com.jotStakeholder.jotStakeHolderService.config.validationsFiles.annotations;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import tz.com.jotStakeholder.jotStakeHolderService.config.validationsFiles.validators.EnumValueValidator;

import java.lang.annotation.*;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = EnumValueValidator.class)
@Documented
public @interface EnumValue {

    String message() default "Invalid enum value";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    Class<? extends Enum<?>> enumClass();
}
