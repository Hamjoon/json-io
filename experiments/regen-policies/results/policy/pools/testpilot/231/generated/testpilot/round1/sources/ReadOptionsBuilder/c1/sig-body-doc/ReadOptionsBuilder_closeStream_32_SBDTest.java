package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#closeStream(boolean)}.
 */
public class ReadOptionsBuilder_closeStream_32_SBDTest {

    @Test
    public void testCloseStream() throws Exception {
        // 1. Verify the default value is true
        ReadOptionsBuilder defaultBuilder = new ReadOptionsBuilder();
        Object defaultOptions = defaultBuilder.build();
        boolean defaultClose = getCloseStreamFlag(defaultOptions);
        assertTrue("The default closeStream flag should be true", defaultClose);

        // 2. Set the flag to false and verify the change is reflected
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Object options = builder.closeStream(false).build();
        boolean close = getCloseStreamFlag(options);
        assertFalse("The closeStream flag should be false after calling closeStream(false)", close);
    }

    /**
     * Uses reflection to read the {@code closeStream} field from the ReadOptions instance.
     *
     * @param options the ReadOptions object returned by the builder
     * @return the value of the {@code closeStream} field
     * @throws Exception if reflection fails
     */
    private static boolean getCloseStreamFlag(Object options) throws Exception {
        Field field = options.getClass().getDeclaredField("closeStream");
        field.setAccessible(true);
        return (Boolean) field.get(options);
    }
}
