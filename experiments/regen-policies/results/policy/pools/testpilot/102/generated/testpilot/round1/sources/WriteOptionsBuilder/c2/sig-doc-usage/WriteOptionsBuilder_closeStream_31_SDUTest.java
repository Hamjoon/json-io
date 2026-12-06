package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_closeStream_31_SDUTest {

    @Test
    public void testCloseStream() {
        // Verify that the default value for closeStream is true
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        assertTrue("Default closeStream should be true", defaultOptions.isCloseStream());

        // Verify that calling closeStream(false) correctly updates the flag
        WriteOptions optionsWithCloseFalse = new WriteOptionsBuilder()
                .closeStream(false)
                .build();
        assertFalse("closeStream should be false after calling closeStream(false)", optionsWithCloseFalse.isCloseStream());

        // Verify that calling closeStream(true) explicitly sets the flag to true
        WriteOptions optionsWithCloseTrue = new WriteOptionsBuilder()
                .closeStream(true)
                .build();
        assertTrue("closeStream should be true after calling closeStream(true)", optionsWithCloseTrue.isCloseStream());
    }
}
