package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_32_SBDUTest {

    @Test
    public void testCloseStream() {
        // Default behavior should close the stream (true)
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertTrue("Default closeStream should be true", defaultOptions.isCloseStream());

        // Explicitly set closeStream to false and verify the built options reflect this
        ReadOptions customOptions = new ReadOptionsBuilder()
                .closeStream(false)
                .build();
        assertFalse("closeStream should be false after calling closeStream(false)", customOptions.isCloseStream());

        // Explicitly set closeStream back to true and verify
        ReadOptions trueOptions = new ReadOptionsBuilder()
                .closeStream(true)
                .build();
        assertTrue("closeStream should be true after calling closeStream(true)", trueOptions.isCloseStream());
    }
}
