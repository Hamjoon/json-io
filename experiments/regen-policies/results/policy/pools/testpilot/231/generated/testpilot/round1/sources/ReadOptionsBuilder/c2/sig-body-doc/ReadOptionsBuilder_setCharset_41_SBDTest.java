package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_setCharset_41_SBDTest {

    @Test
    public void testSetCharset() throws Exception {
        // Arrange
        Charset expected = StandardCharsets.UTF_16;
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act
        builder.setCharset(expected);

        // Use reflection to reach the internal state that stores the charset.
        // The builder holds a private field named "options" (type ReadOptions).
        Object readOptions = getPrivateField(builder, "options");

        // ReadOptions holds a private field named "converterOptions".
        Object converterOptions = getPrivateField(readOptions, "converterOptions");

        // converterOptions holds the charset field we are interested in.
        Charset actual = (Charset) getPrivateField(converterOptions, "charset");

        // Assert
        assertEquals("The charset set via the builder should be stored in the options",
                expected, actual);
    }

    /**
     * Utility method to fetch a private field value via reflection.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the private field
     * @return the value of the field
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = null;
        Class<?> cls = target.getClass();
        // Walk the class hierarchy to find the field (in case it is declared in a superclass)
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
