package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_closeStream_29_SUTest {

    @Test
    public void testCloseStream() {
        // Verify that the default (no call) leaves closeStream as true (the library default)
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        // The default in json‑io is true; adjust if the library defaults differ.
        assertTrue("Default closeStream should be true", defaultOptions.isCloseStream());

        // Explicitly set to false and verify
        WriteOptions falseOption = new WriteOptionsBuilder()
                .closeStream(false)
                .build();
        assertFalse("closeStream should be false when set to false", falseOption.isCloseStream());

        // Explicitly set to true and verify
        WriteOptions trueOption = new WriteOptionsBuilder()
                .closeStream(true)
                .build();
        assertTrue("closeStream should be true when set to true", trueOption.isCloseStream());
    }
}
