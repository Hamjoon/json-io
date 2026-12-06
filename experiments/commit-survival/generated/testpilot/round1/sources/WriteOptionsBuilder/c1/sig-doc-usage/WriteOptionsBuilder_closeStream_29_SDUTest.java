package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link WriteOptionsBuilder#closeStream(boolean)}.
 */
public class WriteOptionsBuilder_closeStream_29_SDUTest {

    @Test
    public void testCloseStream() throws Exception {
        // ----- case 1: explicitly set to true -----
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder().closeStream(true);
        Object optionsTrue = builderTrue.build();

        // Try to read the flag via a conventional getter, falling back to direct field access.
        boolean closeTrue = readCloseStreamFlag(optionsTrue);
        assertTrue("closeStream should be true when set to true", closeTrue);

        // ----- case 2: explicitly set to false -----
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder().closeStream(false);
        Object optionsFalse = builderFalse.build();

        boolean closeFalse = readCloseStreamFlag(optionsFalse);
        assertFalse("closeStream should be false when set to false", closeFalse);
    }

    /**
     * Utility that extracts the {@code closeStream} flag from a WriteOptions instance.
     * Tries the typical getter names first, then falls back to direct field access.
     */
    private static boolean readCloseStreamFlag(Object writeOptions) throws Exception {
        Class<?> clazz = writeOptions.getClass();

        // Preferred: isCloseStream()
        try {
            Method m = clazz.getMethod("isCloseStream");
            return (boolean) m.invoke(writeOptions);
        } catch (NoSuchMethodException ignored) { }

        // Alternate: getCloseStream()
        try {
            Method m = clazz.getMethod("getCloseStream");
            return (boolean) m.invoke(writeOptions);
        } catch (NoSuchMethodException ignored) { }

        // Fallback: direct field access
        Field f = clazz.getDeclaredField("closeStream");
        f.setAccessible(true);
        return (boolean) f.get(writeOptions);
    }
}
