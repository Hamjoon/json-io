package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_32_STest {

    @Test
    public void testCloseStream() throws Exception {
        // Create a new builder instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Verify that the method returns the same builder (fluent API)
        ReadOptionsBuilder returned = builder.closeStream(true);
        assertSame("closeStream should return the same builder instance", builder, returned);

        // Use reflection to inspect the internal close‑stream flag (may be stored directly
        // in the builder or inside the ReadOptions instance that the builder holds)
        assertTrue("closeStream flag should be true after setting true", getCloseStreamFlag(builder));

        // Change the flag to false and verify the change
        builder.closeStream(false);
        assertFalse("closeStream flag should be false after setting false", getCloseStreamFlag(builder));
    }

    /**
     * Retrieves the value of the {@code closeStream} flag from a {@link ReadOptionsBuilder}
     * instance. The flag may be a private field of the builder itself or a private field
     * of the {@link ReadOptions} object that the builder encapsulates.
     *
     * @param builder the builder to inspect
     * @return the current value of the close‑stream flag
     * @throws Exception if reflection fails
     */
    private static boolean getCloseStreamFlag(ReadOptionsBuilder builder) throws Exception {
        // First try to find the field directly on the builder
        try {
            Field closeField = ReadOptionsBuilder.class.getDeclaredField("closeStream");
            closeField.setAccessible(true);
            return (Boolean) closeField.get(builder);
        } catch (NoSuchFieldException ignored) {
            // If not present, the flag is likely stored inside the ReadOptions instance
            Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object options = optionsField.get(builder);
            Field closeField = options.getClass().getDeclaredField("closeStream");
            closeField.setAccessible(true);
            return (Boolean) closeField.get(options);
        }
    }
}
