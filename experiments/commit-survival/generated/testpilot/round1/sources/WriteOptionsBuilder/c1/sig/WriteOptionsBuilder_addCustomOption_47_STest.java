package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomOption_47_STest {

    @Test
    public void testAddCustomOption() {
        // Create a fresh builder
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();

        // Add a couple of custom options and verify that the builder returns itself (fluent API)
        WriteOptionsBuilder returned = builder.addCustomOption("firstKey", "firstValue");
        assertSame("addCustomOption should return the same builder instance for chaining", builder, returned);

        builder.addCustomOption("secondKey", 42);
        builder.addCustomOption("thirdKey", Boolean.TRUE);

        // Build the WriteOptions and verify that the custom options are present and correct
        WriteOptions options = builder.build();

        assertEquals("firstValue", options.getCustomOption("firstKey"));
        assertEquals(42, options.getCustomOption("secondKey"));
        assertEquals(Boolean.TRUE, options.getCustomOption("thirdKey"));

        // Verify that a non‑existent key returns null (default behaviour)
        assertNull(options.getCustomOption("nonExistentKey"));
    }
}
