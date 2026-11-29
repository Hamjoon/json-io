package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_32_SBDUTest {

    @Test
    public void testCloseStream() {
        // Default behavior – closeStream should be true
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertTrue("Default closeStream should be true", defaultOptions.isCloseStream());

        // Explicitly set closeStream to false
        ReadOptions falseOption = new ReadOptionsBuilder()
                .closeStream(false)
                .build();
        assertFalse("closeStream set to false should be reflected", falseOption.isCloseStream());

        // Explicitly set closeStream to true
        ReadOptions trueOption = new ReadOptionsBuilder()
                .closeStream(true)
                .build();
        assertTrue("closeStream set to true should be reflected", trueOption.isCloseStream());
    }
}
