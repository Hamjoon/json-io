package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SUTest {

    @Test
    public void testReturnAsJsonObjects() throws Exception {
        // Build a ReadOptions instance with the returnAsJsonObjects flag enabled
        ReadOptions options = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        // Verify that the flag is indeed set to true
        assertTrue("The returnAsJsonObjects flag should be true after invoking the builder method",
                getReturnAsJsonObjectsFlag(options));

        // Verify that the default (when not set) would be false – this also guards against
        // accidental side‑effects from other builder methods.
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse("The returnAsJsonObjects flag should be false by default",
                getReturnAsJsonObjectsFlag(defaultOptions));
    }

    /**
     * Retrieves the value of the {@code returnAsJsonObjects} flag from a {@link ReadOptions}
     * instance using reflection. This works regardless of whether the library exposes the
     * flag via {@code isReturnAsJsonObjects()}, {@code getReturnAsJsonObjects()}, or any
     * other similarly‑named accessor.
     *
     * @param options the {@link ReadOptions} instance
     * @return the value of the {@code returnAsJsonObjects} flag
     * @throws Exception if reflection fails
     */
    private static boolean getReturnAsJsonObjectsFlag(ReadOptions options) throws Exception {
        Class<?> clazz = options.getClass();

        // Try the most common JavaBean boolean getter first
        try {
            Method isGetter = clazz.getMethod("isReturnAsJsonObjects");
            return (Boolean) isGetter.invoke(options);
        } catch (NoSuchMethodException ignored) {
            // fall‑through to alternative names
        }

        // Some older versions expose the flag via a "get" prefix
        try {
            Method getGetter = clazz.getMethod("getReturnAsJsonObjects");
            return (Boolean) getGetter.invoke(options);
        } catch (NoSuchMethodException ignored) {
            // fall‑through
        }

        // As a last resort, attempt to access the field directly (may be private)
        try {
            java.lang.reflect.Field field = clazz.getDeclaredField("returnAsJsonObjects");
            field.setAccessible(true);
            return field.getBoolean(options);
        } catch (NoSuchFieldException ignored) {
            // No field found – we cannot determine the flag value
        }

        fail("Unable to determine the value of returnAsJsonObjects flag on ReadOptions instance.");
        return false; // unreachable
    }
}
