package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@code closeStream(boolean)} method of {@link ReadOptionsBuilder}.
 * The method should affect the {@code closeStream} flag stored inside the
 * {@link ReadOptions} instance produced by {@code build()}.
 */
public class ReadOptionsBuilder_closeStream_32_SBDTest {

    /**
     * Verifies that the default value of {@code closeStream} is {@code true},
     * that calling {@code closeStream(false)} changes the flag to {@code false},
     * and that calling {@code closeStream(true)} restores it to {@code true}.
     */
    @Test
    public void testCloseStream() throws Exception {
        // default (no explicit call) – should be true
        Object defaultOptions = new ReadOptionsBuilder().build();
        assertTrue("Default closeStream should be true", getCloseStreamFlag(defaultOptions));

        // explicitly set to false
        Object falseOptions = new ReadOptionsBuilder()
                .closeStream(false)
                .build();
        assertFalse("closeStream should be false after calling closeStream(false)", getCloseStreamFlag(falseOptions));

        // explicitly set to true
        Object trueOptions = new ReadOptionsBuilder()
                .closeStream(true)
                .build();
        assertTrue("closeStream should be true after calling closeStream(true)", getCloseStreamFlag(trueOptions));
    }

    /**
     * Uses reflection to read the {@code closeStream} field from the
     * {@link ReadOptions} instance returned by the builder.
     *
     * @param readOptions the object returned by {@code ReadOptionsBuilder.build()}
     * @return the value of the {@code closeStream} flag
     * @throws Exception if the field cannot be accessed
     */
    private static boolean getCloseStreamFlag(Object readOptions) throws Exception {
        Field f = readOptions.getClass().getDeclaredField("closeStream");
        f.setAccessible(true);
        return f.getBoolean(readOptions);
    }
}
