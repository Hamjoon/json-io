package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_31_SUTest {

    @Test
    public void testCloseStream() {
        // Verify that setting closeStream to true is reflected in the built ReadOptions
        ReadOptions optsTrue = new ReadOptionsBuilder()
                .closeStream(true)
                .build();
        assertTrue("closeStream should be true when set to true", optsTrue.isCloseStream());

        // Verify that setting closeStream to false is reflected in the built ReadOptions
        ReadOptions optsFalse = new ReadOptionsBuilder()
                .closeStream(false)
                .build();
        assertFalse("closeStream should be false when set to false", optsFalse.isCloseStream());
    }
}
