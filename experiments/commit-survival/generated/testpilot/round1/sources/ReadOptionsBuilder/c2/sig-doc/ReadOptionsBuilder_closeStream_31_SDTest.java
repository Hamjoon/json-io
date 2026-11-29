package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#closeStream(boolean)}.
 */
public class ReadOptionsBuilder_closeStream_31_SDTest {

    @Test
    public void testCloseStream() throws Exception {
        // 1. Verify the default value (should be true)
        ReadOptionsBuilder defaultBuilder = new ReadOptionsBuilder();
        Object defaultOptions = defaultBuilder.build(); // build returns a ReadOptions instance
        boolean defaultCloseStream = getCloseStreamFlag(defaultOptions);
        assertTrue("Default closeStream flag should be true", defaultCloseStream);

        // 2. Verify that setting closeStream(false) changes the flag
        ReadOptionsBuilder falseBuilder = new ReadOptionsBuilder().closeStream(false);
        Object falseOptions = falseBuilder.build();
        boolean falseCloseStream = getCloseStreamFlag(falseOptions);
        assertFalse("closeStream flag should be false after calling closeStream(false)", falseCloseStream);

        // 3. Verify that setting closeStream(true) explicitly keeps the flag true
        ReadOptionsBuilder trueBuilder = new ReadOptionsBuilder().closeStream(true);
        Object trueOptions = trueBuilder.build();
        boolean trueCloseStream = getCloseStreamFlag(trueOptions);
        assertTrue("closeStream flag should be true after calling closeStream(true)", trueCloseStream);
    }

    /**
     * Uses reflection to read the private {@code closeStream} field from the
     * {@code ReadOptions} instance returned by the builder.
     *
     * @param readOptions the ReadOptions object returned by {@code ReadOptionsBuilder#build()}
     * @return the value of the {@code closeStream} flag
     * @throws Exception if reflection fails
     */
    private static boolean getCloseStreamFlag(Object readOptions) throws Exception {
        // The field name in ReadOptions is expected to be "closeStream"
        Field field = readOptions.getClass().getDeclaredField("closeStream");
        field.setAccessible(true);
        return (Boolean) field.get(readOptions);
    }
}
