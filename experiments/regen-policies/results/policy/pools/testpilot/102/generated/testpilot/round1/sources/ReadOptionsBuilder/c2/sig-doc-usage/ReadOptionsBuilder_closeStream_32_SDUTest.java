package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_32_SDUTest {

    @Test
    public void testCloseStream() {
        // Default behavior – the builder should create options that close the stream.
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertTrue("Default closeStream should be true", defaultOptions.isCloseStream());

        // Explicitly disable closing – the flag must be false in the built options.
        ReadOptions disabledOptions = new ReadOptionsBuilder()
                .closeStream(false)
                .build();
        assertFalse("closeStream should be false when set to false", disabledOptions.isCloseStream());

        // Explicitly enable closing – the flag must be true in the built options.
        ReadOptions enabledOptions = new ReadOptionsBuilder()
                .closeStream(true)
                .build();
        assertTrue("closeStream should be true when set to true", enabledOptions.isCloseStream());
    }
}
