package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#closeStream(boolean)}.
 */
public class ReadOptionsBuilder_closeStream_31_SBDTest {

    /**
     * Verifies that the {@code closeStream} flag in the underlying {@code ReadOptions}
     * instance is {@code true} by default and can be changed to {@code false}
     * (or any other value) via the builder method.
     */
    @Test
    public void testCloseStream() throws Exception {
        // Create a fresh builder – the default should be true.
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Obtain the private 'options' field from the builder.
        Object options = getPrivateField(builder, "options");
        // The default value must be true.
        assertTrue("closeStream should be true by default",
                (boolean) getPrivateField(options, "closeStream"));

        // Change the flag to false using the builder method.
        builder.closeStream(false);

        // The same options instance is mutated; verify the new value.
        Object mutatedOptions = getPrivateField(builder, "options");
        assertFalse("closeStream should be false after calling closeStream(false)",
                (boolean) getPrivateField(mutatedOptions, "closeStream"));
    }

    /**
     * Utility to read a private (or otherwise inaccessible) field via reflection.
     *
     * @param target the object containing the field
     * @param name   the field name
     * @return the field's value
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String name) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }
}
