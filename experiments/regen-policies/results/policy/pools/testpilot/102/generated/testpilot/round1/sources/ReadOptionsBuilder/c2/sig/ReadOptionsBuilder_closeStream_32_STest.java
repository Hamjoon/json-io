package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_32_STest {

    @Test
    public void testCloseStream() {
        // Verify that the builder returns itself for fluent usage
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        assertSame("closeStream should return the same builder instance", builder, builder.closeStream(true));

        // Build options with closeStream = true and verify the flag
        ReadOptions optsTrue = builder.closeStream(true).build();
        assertTrue("ReadOptions should have closeStream == true", optsTrue.isCloseStream());

        // Build options with closeStream = false and verify the flag
        ReadOptions optsFalse = new ReadOptionsBuilder().closeStream(false).build();
        assertFalse("ReadOptions should have closeStream == false", optsFalse.isCloseStream());
    }
}
