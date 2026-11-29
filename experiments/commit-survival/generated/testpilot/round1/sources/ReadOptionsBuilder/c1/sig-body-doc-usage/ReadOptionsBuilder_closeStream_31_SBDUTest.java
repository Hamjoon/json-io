package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_31_SBDUTest {

    @Test
    public void testCloseStream() {
        // Verify the default value (should be true)
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertTrue("Default closeStream should be true", defaultOptions.isCloseStream());

        // Verify that setting the flag to false is honoured
        ReadOptions falseOptions = new ReadOptionsBuilder()
                .closeStream(false)
                .build();
        assertFalse("closeStream set to false should be reflected", falseOptions.isCloseStream());

        // Verify that setting the flag to true explicitly is also honoured
        ReadOptions trueOptions = new ReadOptionsBuilder()
                .closeStream(true)
                .build();
        assertTrue("closeStream set to true should be reflected", trueOptions.isCloseStream());
    }
}
