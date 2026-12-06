package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Fixed test for {@link WriteOptionsBuilder#closeStream(boolean)}.
 *
 * The original test accessed a non‑existent field {@code closeStream} via reflection,
 * which caused a {@code NoSuchFieldException}.  The {@code WriteOptions} class
 * exposes the setting through an accessor method (either {@code isCloseStream()}
 * or {@code getCloseStream()}).  This version uses reflection to locate the
 * appropriate accessor and validates the default and custom values.
 */
public class WriteOptionsBuilder_closeStream_29_SBDTest {

    /** Helper that obtains the boolean value of the “close stream” flag from a {@link WriteOptions} instance. */
    private static boolean getCloseStreamFlag(WriteOptions options) throws Exception {
        // Prefer the conventional “isX” boolean getter; fall back to “getX” if needed.
        Method accessor;
        try {
            accessor = WriteOptions.class.getMethod("isCloseStream");
        } catch (NoSuchMethodException e) {
            accessor = WriteOptions.class.getMethod("getCloseStream");
        }
        accessor.setAccessible(true);
        return (Boolean) accessor.invoke(options);
    }

    @Test
    public void testCloseStream() throws Exception {
        // 1️⃣ Default builder – closeStream should be true
        WriteOptionsBuilder defaultBuilder = new WriteOptionsBuilder();
        WriteOptions defaultOptions = defaultBuilder.build();

        boolean defaultCloseStream = getCloseStreamFlag(defaultOptions);
        assertTrue("Default closeStream should be true", defaultCloseStream);

        // 2️⃣ Explicitly set closeStream to false and verify the built options reflect that
        WriteOptionsBuilder customBuilder = new WriteOptionsBuilder();
        customBuilder.closeStream(false);
        WriteOptions customOptions = customBuilder.build();

        boolean customCloseStream = getCloseStreamFlag(customOptions);
        assertFalse("closeStream should be false after calling closeStream(false)", customCloseStream);
    }
}
