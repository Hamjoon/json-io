package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumsAsString_27_SDTest {

    @Test
    public void testWriteEnumsAsString() {
        // Build a WriteOptions instance with the writeEnumsAsString option enabled
        WriteOptions options = WriteOptionsBuilder.builder()
                .writeEnumsAsString()
                .build();

        // The flag that controls writing enums as their name should be true
        assertTrue("writeEnumsAsString should be enabled", options.isWriteEnumsAsString());

        // The mutually‑exclusive flags for the other enum representations must be false
        assertFalse("writeEnumsUsingToString should be disabled when writeEnumsAsString is used",
                options.isWriteEnumsUsingToString());
        assertFalse("writeEnumsUsingOrdinal should be disabled when writeEnumsAsString is used",
                options.isWriteEnumsUsingOrdinal());
    }
}
