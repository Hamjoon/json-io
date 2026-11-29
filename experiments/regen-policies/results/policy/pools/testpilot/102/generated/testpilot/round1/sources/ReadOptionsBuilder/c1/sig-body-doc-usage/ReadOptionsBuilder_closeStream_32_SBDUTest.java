package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#closeStream(boolean)}.
 */
public class ReadOptionsBuilder_closeStream_32_SBDUTest {

    @Test
    public void testCloseStream() throws Exception {
        // 1. Verify default value (should be true)
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        boolean defaultClose = getCloseStreamFlag(defaultOptions);
        assertTrue("Default closeStream should be true", defaultClose);

        // 2. Set closeStream to false and verify the flag is stored
        ReadOptions falseOptions = new ReadOptionsBuilder()
                .closeStream(false)
                .build();
        boolean falseClose = getCloseStreamFlag(falseOptions);
        assertFalse("closeStream should be false after calling closeStream(false)", falseClose);

        // 3. Set closeStream back to true and verify
        ReadOptions trueOptions = new ReadOptionsBuilder()
                .closeStream(true)
                .build();
        boolean trueClose = getCloseStreamFlag(trueOptions);
        assertTrue("closeStream should be true after calling closeStream(true)", trueClose);
    }

    /**
     * Uses reflection to read the private {@code closeStream} field from a {@link ReadOptions}
     * instance. This avoids a dependency on a public getter that may not exist.
     */
    private static boolean getCloseStreamFlag(ReadOptions options) throws Exception {
        Field field = ReadOptions.class.getDeclaredField("closeStream");
        field.setAccessible(true);
        return (Boolean) field.get(options);
    }
}
