package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_closeStream_29_SDTest {

    @Test
    public void testCloseStream() {
        // By default the builder should close the stream (true)
        WriteOptionsBuilder defaultBuilder = new WriteOptionsBuilder();
        WriteOptions defaultOptions = defaultBuilder.build();
        assertTrue("Default closeStream should be true", defaultOptions.isCloseStream());

        // Set closeStream to false and verify the flag changes
        defaultBuilder.closeStream(false);
        WriteOptions falseOptions = defaultBuilder.build();
        assertFalse("closeStream should be false after setting to false", falseOptions.isCloseStream());

        // Verify that the method returns the same builder instance for chaining
        WriteOptionsBuilder chainedBuilder = new WriteOptionsBuilder().closeStream(true);
        WriteOptions trueOptions = chainedBuilder.build();
        assertTrue("Chained closeStream(true) should result in true", trueOptions.isCloseStream());

        // Ensure that calling closeStream again updates the flag correctly
        chainedBuilder.closeStream(false);
        WriteOptions updatedOptions = chainedBuilder.build();
        assertFalse("After chaining closeStream(false) the flag should be false", updatedOptions.isCloseStream());
    }
}
