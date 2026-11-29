package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_forceMapOutputAsTwoArrays_28_SDTest {

    @Test
    public void testForceMapOutputAsTwoArrays() throws Exception {
        // Use the official builder factory method – it guarantees a clean, correctly‑typed instance
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();

        // 1️⃣ Verify the fluent API – the method must return the same builder instance
        WriteOptionsBuilder returned = builder.forceMapOutputAsTwoArrays(true);
        assertSame("forceMapOutputAsTwoArrays should return the same builder for chaining", builder, returned);

        // 2️⃣ Build the options and confirm the flag is true
        WriteOptions options = builder.build(); // concrete type is WriteOptions
        boolean flag = readForceMapFlag(options);
        assertTrue("forceMapOutputAsTwoArrays flag should be true after setting it", flag);

        // 3️⃣ Reset the flag to false and verify the change is reflected
        builder.forceMapOutputAsTwoArrays(false);
        options = builder.build();
        flag = readForceMapFlag(options);
        assertFalse("forceMapOutputAsTwoArrays flag should be false after resetting it", flag);
    }

    /**
     * Helper that extracts the {@code forceMapOutputAsTwoArrays} value from a WriteOptions instance.
     * Tries a public getter first; if not present, falls back to direct field access via reflection.
     */
    private static boolean readForceMapFlag(Object writeOptions) throws Exception {
        try {
            Method getter = writeOptions.getClass().getMethod("isForceMapOutputAsTwoArrays");
            return (Boolean) getter.invoke(writeOptions);
        } catch (NoSuchMethodException ignored) {
            Field field = writeOptions.getClass().getDeclaredField("forceMapOutputAsTwoArrays");
            field.setAccessible(true);
            return (Boolean) field.get(writeOptions);
        }
    }
}
