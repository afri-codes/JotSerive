package tz.com.jotStakeholder.jotStakeHolderService.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Class-level conditional-required constraint: when a trigger field carries data, one or
 * more dependent fields must not be null.
 *
 * <p>The trigger fires when {@link #ifField()} is present (not null, and not blank for
 * Strings). When triggered, every field listed in {@link #requiredFields()} must be
 * non-null (and non-blank for Strings); the violation is reported against each offending
 * field.
 *
 * <pre>{@code
 * @RequiredWhenPresent(ifField = "idType", requiredFields = "idNumber")
 * public class PersonDto { ... }
 * }</pre>
 *
 * <p>Repeatable, so several rules can be declared on the same type. See
 * {@link RequiredWhenAbsent} for the inverse (trigger-on-absence) constraint, and
 * {@link ConditionalDataValidator} to require fields only for specific trigger values.
 */
@Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = RequiredWhenPresentValidator.class)
@Documented
@Repeatable(RequiredWhenPresent.List.class)
public @interface RequiredWhenPresent {

    String message() default "Required data is missing";

    /** Name of the field whose presence triggers the requirement. */
    String ifField();

    /** Fields that must not be null (nor blank, for Strings) once the trigger fires. */
    String[] requiredFields();

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    @Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE})
    @Retention(RetentionPolicy.RUNTIME)
    @Documented
    @interface List {
        RequiredWhenPresent[] value();
    }
}
