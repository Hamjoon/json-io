package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link WriteOptionsBuilder#closeStream(boolean)}.
 */
public class WriteOptionsBuilder_closeStream_31_SBDTest {

    @Test
    public void testCloseStream() {
        // default builder – should have closeStream = true
        WriteOptionsBuilder defaultBuilder = new WriteOptionsBuilder();
        WriteOptions defaultOptions = defaultBuilder.build(); // returns WriteOptions
        assertTrue("Default closeStream should be true", defaultOptions.isCloseStream());

        // builder with closeStream set to false
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.closeStream(false);
        WriteOptions options = builder.build();
        assertFalse("closeStream should be false after calling closeStream(false)", options.isCloseStream());

        // builder with closeStream set back to true
        builder.closeStream(true);
        WriteOptions optionsTrue = builder.build();
        assertTrue("closeStream should be true after calling closeStream(true)", optionsTrue.isCloseStream());
    }
}
