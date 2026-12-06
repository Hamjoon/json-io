package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#closeStream(boolean)}.
 */
public class WriteOptionsBuilder_closeStream_31_STest {

    @Test
    public void testCloseStream() throws Exception {
        // Arrange: create a fresh builder (default closeStream is true)
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: set closeStream to false and capture the returned builder
        WriteOptionsBuilder returned = builder.closeStream(false);

        // Assert 1: the method returns the same builder instance (fluent API)
        assertSame("closeStream should return the same builder instance", builder, returned);

        // Assert 2: the internal closeStream flag is now false
        Field closeStreamField = WriteOptionsBuilder.class.getDeclaredField("closeStream");
        closeStreamField.setAccessible(true);
        boolean flagValue = (boolean) closeStreamField.get(builder);
        assertFalse("closeStream flag should be false after calling closeStream(false)", flagValue);

        // Act again: set closeStream back to true
        builder.closeStream(true);
        boolean flagValueTrue = (boolean) closeStreamField.get(builder);
        assertTrue("closeStream flag should be true after calling closeStream(true)", flagValueTrue);
    }
}
