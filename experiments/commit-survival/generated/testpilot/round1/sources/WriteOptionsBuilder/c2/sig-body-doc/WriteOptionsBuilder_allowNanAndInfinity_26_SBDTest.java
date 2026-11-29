package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@code allowNanAndInfinity(boolean)} method of {@link WriteOptionsBuilder}.
 * The test verifies that the internal {@code options.allowNanAndInfinity} flag is set
 * correctly for both {@code true} and {@code false} values.
 */
public class WriteOptionsBuilder_allowNanAndInfinity_26_SBDTest {

    @Test
    public void testAllowNanAndInfinity() throws Exception {
        // Create a fresh builder instance.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // --------------------------------------------------------------------
        // 1) Set the flag to true and verify the internal state.
        // --------------------------------------------------------------------
        builder.allowNanAndInfinity(true);

        // The builder holds an internal "options" object; retrieve it via reflection.
        Object options = getPrivateField(builder, "options");
        // Inside the options object there is a boolean field named "allowNanAndInfinity".
        boolean flagTrue = (boolean) getPrivateField(options, "allowNanAndInfinity");
        assertTrue("allowNanAndInfinity should be true after calling allowNanAndInfinity(true)", flagTrue);

        // --------------------------------------------------------------------
        // 2) Set the flag to false and verify the internal state changes.
        // --------------------------------------------------------------------
        builder.allowNanAndInfinity(false);
        boolean flagFalse = (boolean) getPrivateField(options, "allowNanAndInfinity");
        assertFalse("allowNanAndInfinity should be false after calling allowNanAndInfinity(false)", flagFalse);
    }

    /**
     * Utility method to read a private (or otherwise inaccessible) field via reflection.
     *
     * @param target    the object from which to read the field
     * @param fieldName the name of the field
     * @return the value of the field
     * @throws Exception if the field cannot be accessed
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Class<?> clazz = target.getClass();
        Field field = null;
        // Walk the class hierarchy to find the field (in case it's declared in a superclass).
        while (clazz != null) {
            try {
                field = clazz.getDeclaredField(fieldName);
                break;
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        if (field == null) {
            fail("Field '" + fieldName + "' not found in class hierarchy of " + target.getClass());
        }
        field.setAccessible(true);
        return field.get(target);
    }
}
