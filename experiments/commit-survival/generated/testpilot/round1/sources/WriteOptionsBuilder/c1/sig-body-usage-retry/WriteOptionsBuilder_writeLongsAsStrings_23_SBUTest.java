package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_23_SBUTest {

    @Test
    public void testWriteLongsAsStrings() {
        // Build options with writeLongsAsStrings set to true
        WriteOptions optsTrue = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();

        // Build options with writeLongsAsStrings set to false
        WriteOptions optsFalse = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();

        // Use the public accessor if it exists; otherwise fall back to reflection.
        boolean flagTrue = readWriteLongsAsStrings(optsTrue);
        boolean flagFalse = readWriteLongsAsStrings(optsFalse);

        assertTrue("writeLongsAsStrings should be true when set to true", flagTrue);
        assertFalse("writeLongsAsStrings should be false when set to false", flagFalse);
    }

    /**
     * Retrieves the value of the writeLongsAsStrings flag from a {@link WriteOptions}
     * instance. The implementation first tries the public getter that the current
     * library version provides. If that getter is not present (e.g., older versions),
     * it falls back to reflection on the private field.
     *
     * @param options the WriteOptions instance
     * @return the value of the writeLongsAsStrings flag
     */
    private static boolean readWriteLongsAsStrings(WriteOptions options) {
        // 1️⃣ Try the public getter that newer versions expose.
        try {
            return (boolean) options.getClass()
                    .getMethod("isWriteLongsAsStrings")
                    .invoke(options);
        } catch (NoSuchMethodException ignored) {
            // continue to next strategy
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke isWriteLongsAsStrings()", e);
        }

        // 2️⃣ Some versions may use a different getter name.
        try {
            return (boolean) options.getClass()
                    .getMethod("getWriteLongsAsStrings")
                    .invoke(options);
        } catch (NoSuchMethodException ignored) {
            // continue to next strategy
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke getWriteLongsAsStrings()", e);
        }

        // 3️⃣ As a last resort, read the private field directly.
        try {
            java.lang.reflect.Field field = WriteOptions.class.getDeclaredField("writeLongsAsString");
            field.setAccessible(true);
            return (Boolean) field.get(options);
        } catch (NoSuchFieldException ignored) {
            // The field name may be plural in some releases.
        } catch (Exception e) {
            throw new RuntimeException("Failed to read writeLongsAsString field", e);
        }

        // 4️⃣ Try the plural form of the field name.
        try {
            java.lang.reflect.Field field = WriteOptions.class.getDeclaredField("writeLongsAsStrings");
            field.setAccessible(true);
            return (Boolean) field.get(options);
        } catch (Exception e) {
            throw new RuntimeException("Unable to determine writeLongsAsStrings flag", e);
        }
    }
}
