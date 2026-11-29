package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests that {@link WriteOptionsBuilder#writeLongsAsStrings(boolean)} correctly records the
 * requested setting in the {@link WriteOptions} instance produced by {@code build()}.
 */
public class WriteOptionsBuilder_writeLongsAsStrings_23_SUTest {

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // ----- true case -------------------------------------------------------
        WriteOptions trueOpts = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();

        assertTrue("writeLongsAsStrings should be true when set to true",
                readWriteLongsAsStrings(trueOpts));

        // ----- false case ------------------------------------------------------
        WriteOptions falseOpts = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();

        assertFalse("writeLongsAsStrings should be false when set to false",
                readWriteLongsAsStrings(falseOpts));
    }

    /**
     * Reads the {@code writeLongsAsStrings} flag from a {@link WriteOptions} instance.
     * The flag may be exposed via a public accessor (e.g., {@code isWriteLongsAsStrings})
     * or as a private field. This helper tries the accessor first and falls back to
     * field access if necessary, keeping the test robust against implementation changes.
     */
    private static boolean readWriteLongsAsStrings(WriteOptions opts) throws Exception {
        // Try a conventional boolean accessor first.
        try {
            Method accessor = opts.getClass().getMethod("isWriteLongsAsStrings");
            return (Boolean) accessor.invoke(opts);
        } catch (NoSuchMethodException ignored) {
            // No accessor – fall back to field access.
        }

        // Look for a field named "writeLongsAsStrings" (could be private).
        Field field = opts.getClass().getDeclaredField("writeLongsAsStrings");
        field.setAccessible(true);
        return (Boolean) field.get(opts);
    }
}
