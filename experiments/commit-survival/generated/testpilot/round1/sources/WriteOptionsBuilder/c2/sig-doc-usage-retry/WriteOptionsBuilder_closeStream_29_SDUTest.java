package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_closeStream_29_SDUTest {

    @Test
    public void testCloseStream() {
        // Build options with closeStream set to true
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .closeStream(true)
                .build();

        // Build options with closeStream set to false
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .closeStream(false)
                .build();

        // Use the public accessor instead of reflection
        boolean actualTrue = optionsTrue.isCloseStream();
        boolean actualFalse = optionsFalse.isCloseStream();

        // Verify that the flag was correctly stored
        assertTrue("closeStream should be true when set to true", actualTrue);
        assertFalse("closeStream should be false when set to false", actualFalse);
    }
}
