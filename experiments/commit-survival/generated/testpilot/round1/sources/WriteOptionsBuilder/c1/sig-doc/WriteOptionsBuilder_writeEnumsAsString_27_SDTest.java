package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumsAsString_27_SDTest {

    @Test
    public void testWriteEnumsAsString() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable the writeEnumsAsString option and build the options object
        WriteOptions options = builder.writeEnumsAsString().build();

        // Assert: the flag controlling enum‑as‑String output must be true
        assertTrue("writeEnumsAsString should be enabled after calling writeEnumsAsString()", 
                   options.isWriteEnumsAsString());
    }
}
