package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumsAsString_27_SDTest {

    @Test
    public void testWriteEnumsAsString() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable the writeEnumsAsString option and build the options object
        WriteOptions options = builder.writeEnumsAsString().build();

        // Assert: the flag controlling enum‑as‑String output must be true.
        // Use reflection to read the private field because the public getter name
        // may differ between library versions.
        Field f = options.getClass().getDeclaredField("writeEnumsAsString");
        f.setAccessible(true);
        boolean value = (Boolean) f.get(options);
        assertTrue("writeEnumsAsString should be enabled after calling writeEnumsAsString()", value);
    }
}
