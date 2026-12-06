package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumsAsString_27_SDTest {

    @Test
    public void testWriteEnumsAsString() {
        // Create a builder instance (the library does not provide a static builder() method)
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Enable the writeEnumsAsString option and build the WriteOptions object
        WriteOptions options = builder
                .writeEnumsAsString()
                .build();

        // The flag that controls writing enums as their name should be true
        assertTrue("writeEnumsAsString should be enabled", options.writeEnumsAsString);

        // The mutually‑exclusive flags for the other enum representations must be false
        assertFalse("writeEnumsUsingToString should be disabled when writeEnumsAsString is used",
                options.writeEnumsUsingToString);
        assertFalse("writeEnumsUsingOrdinal should be disabled when writeEnumsAsString is used",
                options.writeEnumsUsingOrdinal);
    }
}
