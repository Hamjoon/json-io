package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the {@code closeStream(boolean)} method of {@link ReadOptionsBuilder}.
 * The test verifies that the flag set via the builder is correctly transferred
 * to the resulting {@link ReadOptions} instance.
 */
public class ReadOptionsBuilder_closeStream_31_SDTest {

    @Test
    public void testCloseStream() throws Exception {
        // ----- case 1: closeStream set to true (default behaviour) -----
        ReadOptionsBuilder builderTrue = new ReadOptionsBuilder().closeStream(true);
        ReadOptions optionsTrue = builderTrue.build();
        boolean flagTrue = extractCloseStreamFlag(optionsTrue);
        assertTrue("closeStream flag should be true when set to true", flagTrue);

        // ----- case 2: closeStream set to false -----
        ReadOptionsBuilder builderFalse = new ReadOptionsBuilder().closeStream(false);
        ReadOptions optionsFalse = builderFalse.build();
        boolean flagFalse = extractCloseStreamFlag(optionsFalse);
        assertFalse("closeStream flag should be false when set to false", flagFalse);
    }

    /**
     * Retrieves the value of the internal {@code closeStream} flag from a {@link ReadOptions}
     * instance. The implementation first tries to call a public accessor (e.g. {@code isCloseStream}
     * or {@code getCloseStream}). If such a method does not exist, it falls back to direct field
     * access via reflection.
     *
     * @param options the {@link ReadOptions} instance created by the builder
     * @return the value of the internal {@code closeStream} flag
     * @throws Exception if the flag cannot be accessed
     */
    private static boolean extractCloseStreamFlag(ReadOptions options) throws Exception {
        // Try a conventional getter first
        try {
            Method getter = options.getClass().getMethod("isCloseStream");
            return (Boolean) getter.invoke(options);
        } catch (NoSuchMethodException ignored) {
            // continue to next attempt
        }

        try {
            Method getter = options.getClass().getMethod("getCloseStream");
            return (Boolean) getter.invoke(options);
        } catch (NoSuchMethodException ignored) {
            // continue to next attempt
        }

        // Fallback to direct field access
        Field field = options.getClass().getDeclaredField("closeStream");
        field.setAccessible(true);
        return (Boolean) field.get(options);
    }
}
