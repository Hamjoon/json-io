package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomOption_45_SDTest {

    @Test
    public void testAddCustomOption() {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Verify that the method returns the same builder instance (for chaining)
        ReadOptionsBuilder returned = builder.addCustomOption("firstKey", "firstValue");
        assertSame("addCustomOption should return the same builder for chaining", builder, returned);

        // Add a second custom option
        builder.addCustomOption("secondKey", 42);

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Verify that both custom options are present and correctly stored
        assertEquals("firstValue", options.getCustomOption("firstKey"));
        assertEquals(42, options.getCustomOption("secondKey"));

        // Verify that a non‑existent key returns null (the expected behaviour of the API)
        assertNull("Non‑existent custom option should return null", options.getCustomOption("missingKey"));
    }
}
