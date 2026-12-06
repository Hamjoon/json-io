package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SDUTest {

    /**
     * Helper that extracts the {@code returnJsonObjects} flag from a {@link ReadOptions}
     * instance via reflection. This avoids a direct dependency on the exact getter name,
     * which may vary between library versions.
     */
    private static boolean getReturnJsonObjectsFlag(ReadOptions options) {
        try {
            Field field = options.getClass().getDeclaredField("returnJsonObjects");
            field.setAccessible(true);
            return (boolean) field.get(options);
        } catch (NoSuchFieldException e) {
            // If the field name changes in a future version, fall back to a conventional getter.
            try {
                return (boolean) options.getClass()
                        .getMethod("isReturnJsonObjects")
                        .invoke(options);
            } catch (Exception ignored) {
                // No suitable accessor – re‑throw as a runtime exception to fail the test clearly.
                throw new RuntimeException("Unable to determine returnJsonObjects flag", ignored);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to access returnJsonObjects flag", e);
        }
    }

    @Test
    public void testReturnAsJsonObjects() {
        // Build options without calling returnAsJsonObjects() – the flag should be false by default
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse("Default ReadOptions should not return JSON objects",
                getReturnJsonObjectsFlag(defaultOptions));

        // Build options with returnAsJsonObjects() – the flag should be true
        ReadOptions jsonObjectOptions = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();
        assertTrue("ReadOptions should return JSON objects when returnAsJsonObjects() is called",
                getReturnJsonObjectsFlag(jsonObjectOptions));
    }
}
