package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_31_STest {

    @Test
    public void testCloseStream() {
        // Verify fluent return (the same builder instance is returned)
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.closeStream(true);
        assertSame("closeStream should return the same builder instance", builder, returned);

        // Build options with closeStream set to true and verify the flag
        ReadOptions optsTrue = builder.build();
        assertTrue("ReadOptions should have closeStream == true after calling closeStream(true)",
                optsTrue.isCloseStream());

        // Build a second builder with closeStream set to false and verify the flag
        ReadOptionsBuilder builder2 = new ReadOptionsBuilder();
        builder2.closeStream(false);
        ReadOptions optsFalse = builder2.build();
        assertFalse("ReadOptions should have closeStream == false after calling closeStream(false)",
                optsFalse.isCloseStream());
    }
}
