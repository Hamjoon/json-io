package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Tests for {@link ReadOptionsBuilder#allowNanAndInfinity(boolean)}.
 *
 * The original test accessed a private field {@code allowNanAndInfinity} that no longer exists
 * (or has been renamed) in newer versions of json‑io.  This version first tries to use the
 * public accessor (if present) and falls back to reflection on the field name that existed in
 * older releases.  This makes the test robust across library versions.
 */
public class ReadOptionsBuilder_allowNanAndInfinity_35_STest {

    @Test
    public void testAllowNanAndInfinity() throws Exception {
        // Default (no call) – should be false
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse(getAllowNanAndInfinityFlag(defaultOptions));

        // Explicitly enable – should be true
        ReadOptions enabledOptions = new ReadOptionsBuilder()
                .allowNanAndInfinity(true)
                .build();
        assertTrue(getAllowNanAndInfinityFlag(enabledOptions));

        // Explicitly disable – should be false
        ReadOptions disabledOptions = new ReadOptionsBuilder()
                .allowNanAndInfinity(false)
                .build();
        assertFalse(getAllowNanAndInfinityFlag(disabledOptions));
    }

    /**
     * Retrieves the {@code allowNanAndInfinity} flag from a {@link ReadOptions} instance.
     * <p>
     * The method first looks for a public accessor (e.g. {@code isAllowNanAndInfinity()} or
     * {@code getAllowNanAndInfinity()}).  If none is found, it falls back to accessing the
     * private field via reflection, supporting older library versions.
     *
     * @param options the {@link ReadOptions} instance
     * @return the value of the {@code allowNanAndInfinity} flag
     * @throws Exception if reflection fails
     */
    private static boolean getAllowNanAndInfinityFlag(ReadOptions options) throws Exception {
        // 1️⃣ Try a public accessor method (most recent versions expose it)
        try {
            Method accessor = options.getClass().getMethod("isAllowNanAndInfinity");
            return (boolean) accessor.invoke(options);
        } catch (NoSuchMethodException ignored) {
            // try alternative naming convention
            try {
                Method accessor = options.getClass().getMethod("getAllowNanAndInfinity");
                return (boolean) accessor.invoke(options);
            } catch (NoSuchMethodException ignored2) {
                // continue to field access
            }
        }

        // 2️⃣ Fall back to the private field (older versions)
        Field f = ReadOptions.class.getDeclaredField("allowNanAndInfinity");
        f.setAccessible(true);
        return (boolean) f.get(options);
    }
}
