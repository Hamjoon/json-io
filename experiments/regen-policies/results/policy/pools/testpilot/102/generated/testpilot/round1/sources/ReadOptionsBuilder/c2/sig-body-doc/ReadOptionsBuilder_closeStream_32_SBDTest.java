package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@code closeStream(boolean)} method of {@link ReadOptionsBuilder}.
 * The test verifies that the builder correctly propagates the supplied flag
 * to the resulting {@code ReadOptions} instance.
 */
public class ReadOptionsBuilder_closeStream_32_SBDTest {

    @Test
    public void testCloseStream() throws Exception {
        // 1. Verify default behaviour (should be true)
        ReadOptionsBuilder defaultBuilder = new ReadOptionsBuilder();
        Object defaultOptions = defaultBuilder.build();               // returns a ReadOptions instance
        Field closeStreamField = defaultOptions.getClass().getDeclaredField("closeStream");
        closeStreamField.setAccessible(true);
        boolean defaultValue = (Boolean) closeStreamField.get(defaultOptions);
        assertTrue("Default closeStream should be true", defaultValue);

        // 2. Set the flag to false and verify it is reflected in the built options
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.closeStream(false);
        Object options = builder.build();
        Field field = options.getClass().getDeclaredField("closeStream");
        field.setAccessible(true);
        boolean actual = (Boolean) field.get(options);
        assertFalse("closeStream should be false after calling closeStream(false)", actual);
    }
}
