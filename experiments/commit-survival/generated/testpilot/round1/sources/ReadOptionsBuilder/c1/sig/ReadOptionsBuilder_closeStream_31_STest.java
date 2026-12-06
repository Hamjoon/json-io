package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_31_STest {

    @Test
    public void testCloseStream() {
        // Verify fluent API (method returns the same builder)
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.closeStream(false);
        assertSame("closeStream should return the same builder instance", builder, returned);

        // Build options and verify the flag is set to false
        ReadOptions opts = builder.build();
        assertFalse("closeStream flag should be false after setting false", opts.isCloseStream());

        // Reset builder, set flag to true and verify
        builder = new ReadOptionsBuilder();
        builder.closeStream(true);
        opts = builder.build();
        assertTrue("closeStream flag should be true after setting true", opts.isCloseStream());
    }
}
