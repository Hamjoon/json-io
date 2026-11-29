package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_32_SDTest {

    @Test
    public void testCloseStream() {
        // Default behavior – the builder should create options with closeStream = true
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertTrue("Default closeStream should be true", defaultOptions.isCloseStream());

        // Explicitly set closeStream to false and verify the flag is propagated
        ReadOptions falseOptions = new ReadOptionsBuilder()
                .closeStream(false)
                .build();
        assertFalse("closeStream should be false when set to false", falseOptions.isCloseStream());

        // Explicitly set closeStream to true and verify the flag is propagated
        ReadOptions trueOptions = new ReadOptionsBuilder()
                .closeStream(true)
                .build();
        assertTrue("closeStream should be true when set to true", trueOptions.isCloseStream());
    }
}
