package tz.com.jotStakeholder.jotStakeHolderService.config.validationsFiles.validators;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.stereotype.Component;
import tz.com.jotStakeholder.jotStakeHolderService.config.validationsFiles.annotations.LookExist;

@Component
public class LookExistValidator
        implements ConstraintValidator<LookExist, Object> {

    @PersistenceContext
    private EntityManager entityManager;

    private Class<?> entity;
    private String fieldName;
    private boolean allowNull;

    @Override
    public void initialize(LookExist annotation) {
        this.entity = annotation.entity();
        this.fieldName = annotation.fieldName();
        this.allowNull = annotation.allowNull();
    }

    @Override
    public boolean isValid(
            Object value,
            ConstraintValidatorContext context
    ) {

        if (value == null) {
            return allowNull;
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

        return count > 0;
    }
}
