package tz.com.jotStakeholder.jotStakeHolderService.validation;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tz.com.jotStakeholder.jotStakeHolderService.cache.CacheService;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Component
@Slf4j
public class LookupDataValidation implements ConstraintValidator<LookupExists, Object> {

    private final CacheService cacheService;
    private final EntityManager entityManager;

    private Class<?> entity;
    private String entityAttribute;
    private boolean useDbOnly;
    private String anotherEntityAttribute;

    public LookupDataValidation(CacheService cacheService, EntityManager entityManager) {
        this.cacheService = cacheService;
        this.entityManager = entityManager;
    }

    @Override
    public void initialize(LookupExists annotation) {
        this.entity = annotation.entity();
        this.entityAttribute = annotation.attribute();
        this.useDbOnly = annotation.useDbOnly();
        this.anotherEntityAttribute = annotation.anotherAttribute();
    }


    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null)
            return true;

        // Start Checking on Cached data
        if (!useDbOnly) {
            try {
                List<String> dataList = cacheService.getCachedDataList(entity);
                boolean dataExists = dataList != null && !dataList.isEmpty() && cacheService.getCachedDataList(entity).stream().anyMatch(d -> d != null && d.equals(value.toString()));
                if (dataExists)
                    return true;
                log.info("[LookupDataValidation]:: cache-miss for cache-key={} at {}", entity.getSimpleName(), LocalDateTime.now());
            } catch (Exception ex) {
                log.error("[LookupDataValidation.isValid] Operation Error!", ex);
            }
        }

        // Validate entity attribute exists
        boolean noAttribute = Arrays.stream(entity.getDeclaredFields()).noneMatch(f -> f.getName().equals(entityAttribute));
        // Check if it has superClass
        if (noAttribute)
            noAttribute = entity.getSuperclass() == null || Arrays.stream(entity.getSuperclass().getDeclaredFields()).noneMatch(f -> f.getName().equals(entityAttribute));

        if (noAttribute) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                            "attribute " + entityAttribute + " not found" + ": " + value)
                    .addPropertyNode(entityAttribute)
                    .addConstraintViolation();
            return false;
        }

        boolean includeDeleted = Arrays.stream(entity.getDeclaredFields()).anyMatch(f -> f.getName().equals("deleted"));
        String jpql = String.format(
                "SELECT COUNT(data) FROM %s data WHERE %s = :value %s",
                entity.getSimpleName(),
                entityAttribute.equalsIgnoreCase("uid") ? "CAST(data.%s AS string)".formatted(entityAttribute) : entityAttribute,
                includeDeleted ? "AND data.deleted = false" : ""
        );
        log.info("[LookupDataValidation]:: checking data on-DB Entity={}, column={}, and value={} at {}", entity.getSimpleName(), entityAttribute, value, LocalDateTime.now());
        try {
            Query query = entityManager.createQuery(jpql);
            query.setParameter("value", value);

            Long count = (Long) query.getSingleResult();

            if (count != null && count > 0) {
                return true;
            }

            // Check if another Column is passed to check
            if (anotherEntityAttribute != null && !anotherEntityAttribute.isBlank()) {
                String jpqlForAnotherField = String.format(
                        "SELECT COUNT(data) FROM %s data WHERE %s = :value %s",
                        entity.getSimpleName(),
                        anotherEntityAttribute.equalsIgnoreCase("uid") ? "CAST(data.%s AS string)".formatted(anotherEntityAttribute) : anotherEntityAttribute,
                        includeDeleted ? "AND data.deleted = false" : ""
                );
                log.info("[LookupDataValidation]:: checking data on-DB Entity={}, column={}, and value={} at {}", entity.getSimpleName(), anotherEntityAttribute, value, LocalDateTime.now());

                Query queryForAnotherField = entityManager.createQuery(jpqlForAnotherField);
                queryForAnotherField.setParameter("value", value);

                Long countForAnotherField = (Long) queryForAnotherField.getSingleResult();

                if (countForAnotherField != null && countForAnotherField > 0) {
                    return true;
                }
            }

            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                            "Invalid " + entityAttribute + ": " + value)
                    .addPropertyNode(entityAttribute)
                    .addConstraintViolation();
            return false;
        } catch (IllegalArgumentException ex) {
            log.error("[LookupDataValidation.isValid] IllegalArgumentException Error!", ex);

            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                            "Invalid data type for attribute " + entityAttribute + ": " + value)
                    .addPropertyNode(entityAttribute)
                    .addConstraintViolation();
            return false;
        } catch (Exception ex) {
            log.error("[LookupDataValidation.isValid] Operation Error!", ex);
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                            "Failed to Validate data for attribute " + entityAttribute + ": " + value)
                    .addPropertyNode(entityAttribute)
                    .addConstraintViolation();
            return false;
        }
    }

}
