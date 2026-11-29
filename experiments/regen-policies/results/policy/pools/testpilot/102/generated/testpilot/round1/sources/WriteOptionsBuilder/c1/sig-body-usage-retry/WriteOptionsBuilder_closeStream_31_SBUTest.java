package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the {@link WriteOptionsBuilder#closeStream(boolean)} method.
 *
 * The original test accessed a private field named {@code closeStream} directly via reflection.
 * In newer versions of the library the field was renamed/removed and a public accessor
 * {@code isCloseStream()} (or {@code closeStream()}) was added.  This test now works with
 * both the old and the new implementation by first trying to invoke the accessor method
 * and, if that fails, falling back to field access.
 */
public class WriteOptionsBuilder_closeStream_31_SBUTest {

    @Test
    public void testCloseStream() throws Exception {
        // Test with closeStream set to true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optionsTrue = builderTrue.closeStream(true).build();
        boolean flagTrue = readCloseStream(optionsTrue);
        assertTrue("closeStream should be true when set to true", flagTrue);

        // Test with closeStream set to false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optionsFalse = builderFalse.closeStream(false).build();
        boolean flagFalse = readCloseStream(optionsFalse);
        assertFalse("closeStream should be false when set to false", flagFalse);
    }

    /**
     * Reads the {@code closeStream} value from a {@link WriteOptions} instance.
     * <p>
     * The method first looks for a public accessor named {@code isCloseStream} or
     * {@code closeStream}. If neither is present it falls back to direct field access.
     *
     * @param options the WriteOptions instance
     * @return the value of the closeStream flag
     * @throws Exception if reflection fails
     */
    private static boolean readCloseStream(WriteOptions options) throws Exception {
        // 1️⃣ Try a public accessor method (most recent versions)
        try {
            Method accessor = WriteOptions.class.getMethod("isCloseStream");
            return (boolean) accessor.invoke(options);
        } catch (NoSuchMethodException ignored) {
            // try alternative name
            try {
                Method accessor = WriteOptions.class.getMethod("closeStream");
                return (boolean) accessor.invoke(options);
            } catch (NoSuchMethodException ignored2) {
                // continue to field access
            }
        }

        // 2️⃣ Fallback to private field (older versions)
        Field field = WriteOptions.class.getDeclaredField("closeStream");
        field.setAccessible(true);
        return (boolean) field.get(options);
    }
}
