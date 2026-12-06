package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_32_SDTest {

    @Test
    public void testCloseStream() {
        // Verify the default behaviour (should be true)
        ReadOptionsBuilder defaultBuilder = new ReadOptionsBuilder();
        assertTrue("Default closeStream should be true", defaultBuilder.build().isCloseStream());

        // Set closeStream to false and verify
        ReadOptionsBuilder falseBuilder = new ReadOptionsBuilder().closeStream(false);
        ReadOptions optsFalse = falseBuilder.build();
        assertFalse("closeStream set to false should be reflected", optsFalse.isCloseStream());

        // Set closeStream back to true and verify
        ReadOptionsBuilder trueBuilder = new ReadOptionsBuilder().closeStream(true);
        ReadOptions optsTrue = trueBuilder.build();
        assertTrue("closeStream set to true should be reflected", optsTrue.isCloseStream());
    }
}
