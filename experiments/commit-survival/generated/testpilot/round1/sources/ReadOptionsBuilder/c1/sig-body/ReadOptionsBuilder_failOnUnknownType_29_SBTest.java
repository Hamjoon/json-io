package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ReadOptionsBuilder_failOnUnknownType_29_SBTest {

    @Test
    public void testFailOnUnknownType() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – set to true
        builder.failOnUnknownType(true);
        // Use reflection to reach the internal options object and its flag
        Object options = getPrivateField(builder, "options");
        boolean flagTrue = (boolean) getPrivateField(options, "failOnUnknownType");

        // Assert – should be true
        assertTrue("failOnUnknownType should be true after calling failOnUnknownType(true)", flagTrue);

        // Act – set to false
        builder.failOnUnknownType(false);
        boolean flagFalse = (boolean) getPrivateField(options, "failOnUnknownType");

        // Assert – should be false
        assertFalse("failOnUnknownType should be false after calling failOnUnknownType(false)", flagFalse);
    }

    /**
     * Helper that extracts a private field value via reflection.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the field
     * @return the field's value
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = null;
        Class<?> cls = target.getClass();
        // Walk the class hierarchy to find the field
        while (cls != null) {
            try {
                field = cls.getDeclaredField(fieldName);
                break;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        if (field == null) {
            throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy of " + target.getClass());
        }
        field.setAccessible(true);
        return field.get(target);
    }
}
