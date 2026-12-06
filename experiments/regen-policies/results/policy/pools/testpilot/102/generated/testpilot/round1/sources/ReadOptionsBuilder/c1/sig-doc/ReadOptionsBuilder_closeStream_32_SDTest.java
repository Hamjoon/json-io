package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_32_SDTest {

    @Test
    public void testCloseStream() {
        // Verify the default behaviour (should be true)
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        assertTrue("Default closeStream should be true", builder.build().isCloseStream());

        // Set closeStream to false and verify
        ReadOptions optsFalse = builder.closeStream(false).build();
        assertFalse("closeStream set to false should be reflected", optsFalse.isCloseStream());

        // Set closeStream back to true and verify
        ReadOptions optsTrue = builder.closeStream(true).build();
        assertTrue("closeStream set to true should be reflected", optsTrue.isCloseStream());
    }
}
