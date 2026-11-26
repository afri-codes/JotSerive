package tz.com.jotStakeholder.jotStakeHolderService.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Class-level conditional-required constraint: when a trigger field is missing, one or more
 * dependent fields must not be null.
 *
 * <p>The trigger fires when {@link #ifField()} is null (or blank, for Strings). When
 * triggered, every field listed in {@link #requiredFields()} must be non-null (and non-blank
 * for Strings); the violation is reported against each offending field.
 *
 * <pre>{@code
 * @RequiredWhenAbsent(ifField = "dob", requiredFields = "age")
 * @RequiredWhenAbsent(ifField = "nin", requiredFields = {"passportNumber", "passportCountry"})
 * public class PersonDto { ... }
 * }</pre>
 *
 * <p>Repeatable, so several rules can be declared on the same type. See
 * {@link RequiredWhenPresent} for the inverse (trigger-on-presence) constraint.
 */
@Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = RequiredWhenAbsentValidator.class)
@Documented
@Repeatable(RequiredWhenAbsent.List.class)
public @interface RequiredWhenAbsent {

    String message() default "Required data is missing";

    /** Name of the field whose absence triggers the requirement. */
    String ifField();

    /** Fields that must not be null (nor blank, for Strings) once the trigger fires. */
    String[] requiredFields();

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    @Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE})
    @Retention(RetentionPolicy.RUNTIME)
    @Documented
    @interface List {
        RequiredWhenAbsent[] value();
    }
}
