package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_31_SDUTest {

    @Test
    public void testCloseStream() {
        // 1. Verify the default value (should be true)
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertTrue("Default closeStream should be true", defaultOptions.isCloseStream());

        // 2. Verify that setting closeStream(false) is honoured
        ReadOptions falseOptions = new ReadOptionsBuilder()
                .closeStream(false)
                .build();
        assertFalse("closeStream set to false should be reflected", falseOptions.isCloseStream());

        // 3. Verify that setting closeStream(true) overrides the default correctly
        ReadOptions trueOptions = new ReadOptionsBuilder()
                .closeStream(true)
                .build();
        assertTrue("closeStream set to true should be reflected", trueOptions.isCloseStream());
    }
}
