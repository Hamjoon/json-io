package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_32_SDTest {

    @Test
    public void testCloseStream() {
        // By default the closeStream flag should be true
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        assertTrue("Default closeStream should be true", builder.build().isCloseStream());

        // Set the flag to false and verify
        builder.closeStream(false);
        assertFalse("closeStream should be false after calling closeStream(false)",
                builder.build().isCloseStream());

        // Set the flag back to true and verify
        builder.closeStream(true);
        assertTrue("closeStream should be true after calling closeStream(true)",
                builder.build().isCloseStream());
    }
}
