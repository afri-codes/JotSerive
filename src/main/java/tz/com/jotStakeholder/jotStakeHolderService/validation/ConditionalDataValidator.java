package tz.com.jotStakeholder.jotStakeHolderService.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Class-level value-conditional required constraint: when a trigger field holds one of a
 * configured set of values, one or more dependent fields must not be null.
 *
 * <p>The trigger fires when {@link #ifField()} is present and its {@code toString()} matches
 * (case-insensitively) one of {@link #ifValues()}. When {@code ifValues} is empty, any
 * non-null (non-blank) value of {@code ifField} triggers it. When triggered, every field
 * listed in {@link #requiredFields()} must be non-null (and non-blank for Strings); the
 * violation is reported against each offending field.
 *
 * <pre>{@code
 * @ConditionalDataValidator(ifField = "paymentMethod", ifValues = "CARD", requiredFields = {"cardNumber", "expiry"})
 * public class PersonDto { ... }
 * }</pre>
 *
 * <p>Repeatable, so several rules can be declared on the same type. For unconditional
 * presence/absence checks (without matching against specific values) see
 * {@link RequiredWhenPresent} and {@link RequiredWhenAbsent}.
 */
@Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ConditionalDataValidatorImpl.class)
@Documented
@Repeatable(ConditionalDataValidator.List.class)
public @interface ConditionalDataValidator {

    String message() default "Required data is missing";

    /** Name of the field whose presence triggers the requirement. */
    String ifField();

    /**
     * Optional values of {@link #ifField()} that activate the requirement. When empty, any
     * non-null (non-blank) value of {@code ifField} triggers it. Matched case-insensitively.
     */
    String[] ifValues() default {};

    /** Fields that must not be null (nor blank, for Strings) once the trigger fires. */
    String[] requiredFields();

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    @Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE})
    @Retention(RetentionPolicy.RUNTIME)
    @Documented
    @interface List {
        ConditionalDataValidator[] value();
    }
}
