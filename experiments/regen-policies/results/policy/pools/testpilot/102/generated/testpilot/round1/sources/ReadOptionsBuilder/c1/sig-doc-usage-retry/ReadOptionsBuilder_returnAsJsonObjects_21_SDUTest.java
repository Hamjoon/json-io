package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test that the {@link ReadOptionsBuilder#returnAsJsonObjects()} flag is correctly
 * propagated to the {@link ReadOptions} instance.  The test uses reflection to
 * read the private {@code returnJsonObjects} field because the public accessor
 * name may vary between library versions.
 */
public class ReadOptionsBuilder_returnAsJsonObjects_21_SDUTest {

    /**
     * Helper that extracts the value of the private {@code returnJsonObjects}
     * field from a {@link ReadOptions} instance via reflection.
     *
     * @param options the {@link ReadOptions} instance
     * @return the boolean value of the {@code returnJsonObjects} flag
     * @throws RuntimeException if reflection fails
     */
    private static boolean getReturnJsonObjectsFlag(ReadOptions options) {
        try {
            Field field = options.getClass().getDeclaredField("returnJsonObjects");
            field.setAccessible(true);
            return (Boolean) field.get(options);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access returnJsonObjects field", e);
        }
    }

    @Test
    public void testReturnAsJsonObjects() {
        // Build a ReadOptions instance with the returnAsJsonObjects flag enabled
        ReadOptions options = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        // Verify that the flag is indeed set to true
        assertTrue(
                "The returnAsJsonObjects flag should be true after calling returnAsJsonObjects()",
                getReturnJsonObjectsFlag(options)
        );

        // Verify that the default (when the flag is not set) is false
        ReadOptions defaultOptions = new ReadOptionsBuilder()
                .build();

        assertFalse(
                "The returnAsJsonObjects flag should be false by default",
                getReturnJsonObjectsFlag(defaultOptions)
        );
    }
}
