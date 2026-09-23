package tz.com.jotStakeholder.jotStakeHolderService.config.validationsFiles.validators;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.stereotype.Component;
import tz.com.jotStakeholder.jotStakeHolderService.config.validationsFiles.annotations.UniqueField;

@Component
public class UniqueFieldValidator
        implements ConstraintValidator<UniqueField, Object> {

    @PersistenceContext
    private EntityManager entityManager;

    private Class<?> entity;
    private String fieldName;

    @Override
    public void initialize(UniqueField annotation) {
        this.entity = annotation.entity();
        this.fieldName = annotation.fieldName();
    }

    @Override
    public boolean isValid(
            Object value,
            ConstraintValidatorContext context
    ) {

        if (value == null) {
            return true;
        }

        String jpql =
                "SELECT COUNT(e) FROM "
                        + entity.getSimpleName()
                        + " e WHERE e."
                        + fieldName
                        + " = :value";

        Long count = entityManager
                .createQuery(jpql, Long.class)
                .setParameter("value", value)
                .getSingleResult();

        return count == 0;
    }
}