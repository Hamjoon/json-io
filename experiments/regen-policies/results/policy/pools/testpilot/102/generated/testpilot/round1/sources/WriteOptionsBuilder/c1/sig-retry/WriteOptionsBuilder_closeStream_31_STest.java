package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link WriteOptionsBuilder#closeStream(boolean)}.
 */
public class WriteOptionsBuilder_closeStream_31_STest {

    @Test
    public void testCloseStream() {
        // Arrange: create a fresh builder (default closeStream is true)
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: set closeStream to false and capture the returned builder
        WriteOptionsBuilder returned = builder.closeStream(false);

        // Assert 1: the method returns the same builder instance (fluent API)
        assertSame("closeStream should return the same builder instance", builder, returned);

        // Assert 2: the built WriteOptions reflects the flag change
        WriteOptions options = builder.build();
        assertFalse("closeStream flag should be false after calling closeStream(false)",
                options.isCloseStream());

        // Act again: set closeStream back to true
        builder.closeStream(true);
        WriteOptions optionsTrue = builder.build();
        assertTrue("closeStream flag should be true after calling closeStream(true)",
                optionsTrue.isCloseStream());
    }
}
