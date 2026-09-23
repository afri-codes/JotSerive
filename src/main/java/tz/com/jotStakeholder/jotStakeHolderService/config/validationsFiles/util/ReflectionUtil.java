package tz.com.jotStakeholder.jotStakeHolderService.config.validationsFiles.util;

import java.lang.reflect.Field;

public class ReflectionUtil {

    public static Object getFieldValue(
            Object object,
            String fieldName
    ) {

        try {

            Field field = object.getClass()
                    .getDeclaredField(fieldName);

            field.setAccessible(true);

            return field.get(object);

        } catch (Exception e) {
            return null;
        }
    }
}
