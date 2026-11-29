package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_closeStream_33_SUTest {

    @Test
    public void testCloseStream() {
        // Test that closeStream(true) is reflected in the built WriteOptions
        WriteOptions optionsClose = new WriteOptionsBuilder()
                .closeStream(true)
                .build();
        assertTrue("closeStream(true) should result in options.isCloseStream() == true",
                optionsClose.isCloseStream());

        // Test that closeStream(false) is reflected in the built WriteOptions
        WriteOptions optionsNoClose = new WriteOptionsBuilder()
                .closeStream(false)
                .build();
        assertFalse("closeStream(false) should result in options.isCloseStream() == false",
                optionsNoClose.isCloseStream());
    }
}
