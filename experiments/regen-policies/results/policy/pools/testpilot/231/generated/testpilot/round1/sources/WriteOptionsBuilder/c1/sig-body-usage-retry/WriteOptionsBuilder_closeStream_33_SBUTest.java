package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_closeStream_33_SBUTest {

    @Test
    public void testCloseStream() {
        // Test with closeStream set to true
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .closeStream(true)
                .build();

        // The WriteOptions class exposes the value via a public accessor.
        // In the current library the accessor is named isCloseStream().
        assertTrue("closeStream should be true when set to true", optionsTrue.isCloseStream());

        // Test with closeStream set to false
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .closeStream(false)
                .build();

        assertFalse("closeStream should be false when set to false", optionsFalse.isCloseStream());
    }
}
