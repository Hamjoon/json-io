package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#closeStream(boolean)}.
 */
public class WriteOptionsBuilder_closeStream_31_STest {

    @Test
    public void testCloseStream() throws Exception {
        // Arrange – create a fresh builder.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Use reflection to access the private "closeStream" field inside WriteOptionsBuilder.
        Field closeStreamField = WriteOptionsBuilder.class.getDeclaredField("closeStream");
        closeStreamField.setAccessible(true);

        // Act – set the flag to true and verify the internal state.
        WriteOptionsBuilder returned1 = builder.closeStream(true);
        assertSame("Method should return the same builder instance for chaining", builder, returned1);
        Object valueAfterTrue = closeStreamField.get(builder);
        assertTrue("closeStream flag should be true after calling closeStream(true)", (Boolean) valueAfterTrue);

        // Act – set the flag to false and verify the internal state again.
        WriteOptionsBuilder returned2 = builder.closeStream(false);
        assertSame("Method should still return the same builder instance", builder, returned2);
        Object valueAfterFalse = closeStreamField.get(builder);
        assertFalse("closeStream flag should be false after calling closeStream(false)", (Boolean) valueAfterFalse);
    }
}
