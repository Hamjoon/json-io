package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_31_SBDUTest {

    @Test
    public void testCloseStream() {
        // default should be true
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertTrue("Default closeStream should be true", defaultOptions.isCloseStream());

        // explicitly set to false
        ReadOptions falseOptions = new ReadOptionsBuilder()
                .closeStream(false)
                .build();
        assertFalse("closeStream should be false after calling closeStream(false)", falseOptions.isCloseStream());

        // explicitly set back to true
        ReadOptions trueOptions = new ReadOptionsBuilder()
                .closeStream(false)   // start with false
                .closeStream(true)    // change to true
                .build();
        assertTrue("closeStream should be true after calling closeStream(true)", trueOptions.isCloseStream());
    }
}
