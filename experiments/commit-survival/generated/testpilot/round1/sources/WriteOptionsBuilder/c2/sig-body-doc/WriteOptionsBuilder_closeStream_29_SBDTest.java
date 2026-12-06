package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@code closeStream(boolean)} method of {@link WriteOptionsBuilder}.
 */
public class WriteOptionsBuilder_closeStream_29_SBDTest {

    /**
     * Verifies that the {@code closeStream} flag in the underlying {@link WriteOptions}
     * is correctly set to its default value (true) and can be changed via the builder.
     */
    @Test
    public void testCloseStream() throws Exception {
        // Create a fresh builder – the default should be true.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Obtain the private 'options' field from the builder.
        WriteOptions defaultOptions = (WriteOptions) getPrivateField(builder, "options");
        // The default value of closeStream is true.
        assertTrue("Default closeStream should be true", (Boolean) getPrivateField(defaultOptions, "closeStream"));

        // Change the flag to false and verify.
        builder.closeStream(false);
        WriteOptions falseOptions = (WriteOptions) getPrivateField(builder, "options");
        assertFalse("closeStream should be false after setting to false", (Boolean) getPrivateField(falseOptions, "closeStream"));

        // Change the flag back to true and verify.
        builder.closeStream(true);
        WriteOptions trueOptions = (WriteOptions) getPrivateField(builder, "options");
        assertTrue("closeStream should be true after setting to true", (Boolean) getPrivateField(trueOptions, "closeStream"));
    }

    /**
     * Utility method to read a private field via reflection.
     *
     * @param target the object containing the field
     * @param name   the name of the field
     * @return the value of the field
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String name) throws Exception {
        Field field = null;
        Class<?> cls = target.getClass();
        // Walk the class hierarchy to find the field (in case it's declared in a superclass)
        while (cls != null) {
            try {
                field = cls.getDeclaredField(name);
                break;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        if (field == null) {
            throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + target.getClass());
        }
        field.setAccessible(true);
        return field.get(target);
    }
}
