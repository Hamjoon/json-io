package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_closeStream_29_SDTest {

    @Test
    public void testCloseStream() {
        // By default the builder should close the stream (true)
        WriteOptionsBuilder defaultBuilder = new WriteOptionsBuilder();
        assertTrue("Default closeStream should be true", defaultBuilder.isCloseStream());

        // Set closeStream to false and verify the flag changes
        defaultBuilder.closeStream(false);
        assertFalse("closeStream should be false after setting to false", defaultBuilder.isCloseStream());

        // Verify that the method returns the same builder instance for chaining
        WriteOptionsBuilder chainedBuilder = new WriteOptionsBuilder().closeStream(true);
        assertTrue("Chained closeStream(true) should result in true", chainedBuilder.isCloseStream());

        // Ensure that calling closeStream again updates the flag correctly
        chainedBuilder.closeStream(false);
        assertFalse("After chaining closeStream(false) the flag should be false", chainedBuilder.isCloseStream());
    }
}
