package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomOption_49_STest {

    @Test
    public void testAddCustomOption() {
        // Arrange: obtain a fresh builder instance using the public constructor
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add a custom option and capture the returned builder for chaining verification
        WriteOptionsBuilder returned = builder.addCustomOption("myKey", "myValue");

        // Assert: the builder returns itself (fluent API)
        assertSame("addCustomOption should return the same builder instance for chaining", builder, returned);

        // Build the WriteOptions object
        WriteOptions options = builder.build();

        // Verify that the custom option is present and correctly stored
        assertNotNull("WriteOptions should not be null after build()", options);
        assertEquals("Custom option value should match the one supplied",
                "myValue", options.getCustomOption("myKey"));

        // Verify that a non‑existent key yields null (ensures map behaviour)
        assertNull("Unknown custom option keys should return null",
                options.getCustomOption("unknownKey"));
    }
}
