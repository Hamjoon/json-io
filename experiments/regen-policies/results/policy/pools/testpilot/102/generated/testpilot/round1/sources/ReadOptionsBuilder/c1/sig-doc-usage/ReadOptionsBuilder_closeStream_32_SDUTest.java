package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_32_SDUTest {

    @Test
    public void testCloseStream() {
        // Default behavior – closeStream should be true
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertTrue("Default ReadOptions should close the stream", defaultOptions.isCloseStream());

        // Explicitly set closeStream to false and verify the flag is stored
        ReadOptions customOptions = new ReadOptionsBuilder()
                .closeStream(false)
                .build();
        assertFalse("ReadOptions should reflect closeStream set to false", customOptions.isCloseStream());

        // Explicitly set closeStream back to true and verify
        ReadOptions trueOptions = new ReadOptionsBuilder()
                .closeStream(true)
                .build();
        assertTrue("ReadOptions should reflect closeStream set to true", trueOptions.isCloseStream());
    }
}
