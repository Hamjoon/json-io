package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#allowNanAndInfinity(boolean)}.
 */
public class ReadOptionsBuilder_allowNanAndInfinity_35_STest {

    @Test
    public void testAllowNanAndInfinity() throws Exception {
        // Build with allowNanAndInfinity set to true
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.allowNanAndInfinity(true);
        ReadOptions optsTrue = builder.build();

        // Verify the flag is true
        assertTrue("allowNanAndInfinity should be true when set to true", getAllowNanAndInfinity(optsTrue));

        // Re‑use the same builder to set the flag to false
        builder.allowNanAndInfinity(false);
        ReadOptions optsFalse = builder.build();

        // Verify the flag is false
        assertFalse("allowNanAndInfinity should be false when set to false", getAllowNanAndInfinity(optsFalse));
    }

    /**
     * Helper that extracts the {@code allowNanAndInfinity} flag from a {@link ReadOptions}
     * instance. The flag is private, so we use reflection. If a public accessor exists,
     * we prefer that; otherwise we fall back to field access.
     */
    private static boolean getAllowNanAndInfinity(ReadOptions options) throws Exception {
        // Try a public accessor first (e.g., isAllowNanAndInfinity or getAllowNanAndInfinity)
        try {
            return (boolean) options.getClass()
                    .getMethod("isAllowNanAndInfinity")
                    .invoke(options);
        } catch (NoSuchMethodException ignored) {
            // try getter with "get"
            try {
                return (boolean) options.getClass()
                        .getMethod("getAllowNanAndInfinity")
                        .invoke(options);
            } catch (NoSuchMethodException ignored2) {
                // fall back to direct field access
                Field f = options.getClass().getDeclaredField("allowNanAndInfinity");
                f.setAccessible(true);
                return f.getBoolean(options);
            }
        }
    }
}
