package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_forceMapOutputAsTwoArrays_25_STest {

    @Test
    public void testForceMapOutputAsTwoArrays() throws Exception {
        // Create a builder and enable the two‑array map output
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // Verify fluent API returns the same builder instance
        assertSame("forceMapOutputAsTwoArrays should return the builder for chaining",
                builder, builder.forceMapOutputAsTwoArrays(true));

        // Build the options and verify the flag is true
        Object optionsTrue = builder.build();
        boolean flagTrue = readForceMapFlag(optionsTrue);
        assertTrue("forceMapOutputAsTwoArrays(true) should set the flag to true", flagTrue);

        // Now disable the flag and verify it becomes false
        WriteOptionsBuilder builder2 = new WriteOptionsBuilder();
        builder2.forceMapOutputAsTwoArrays(false);
        Object optionsFalse = builder2.build();
        boolean flagFalse = readForceMapFlag(optionsFalse);
        assertFalse("forceMapOutputAsTwoArrays(false) should set the flag to false", flagFalse);
    }

    /**
     * Helper that extracts the internal flag from a WriteOptions instance.
     * Tries a public accessor first; if not present, falls back to reflection on the field.
     */
    private static boolean readForceMapFlag(Object writeOptions) throws Exception {
        Class<?> clazz = writeOptions.getClass();
        try {
            // Prefer a public getter if the library provides one
            return (Boolean) clazz.getMethod("isForceMapOutputAsTwoArrays").invoke(writeOptions);
        } catch (NoSuchMethodException ignored) {
            // Fall back to direct field access
            java.lang.reflect.Field field = clazz.getDeclaredField("forceMapOutputAsTwoArrays");
            field.setAccessible(true);
            return (Boolean) field.get(writeOptions);
        }
    }
}
