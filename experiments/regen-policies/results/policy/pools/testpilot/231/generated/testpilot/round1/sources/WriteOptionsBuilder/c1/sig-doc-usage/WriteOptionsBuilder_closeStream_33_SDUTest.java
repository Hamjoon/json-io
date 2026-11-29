package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_closeStream_33_SDUTest {

    @Test
    public void testCloseStream() {
        // Default behavior – closeStream should be true when not explicitly set
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        assertTrue("Default closeStream should be true", defaultOptions.isCloseStream());

        // Explicitly set closeStream to false
        WriteOptions falseOptions = new WriteOptionsBuilder()
                .closeStream(false)
                .build();
        assertFalse("closeStream should be false when set to false", falseOptions.isCloseStream());

        // Explicitly set closeStream to true
        WriteOptions trueOptions = new WriteOptionsBuilder()
                .closeStream(true)
                .build();
        assertTrue("closeStream should be true when set to true", trueOptions.isCloseStream());
    }
}
