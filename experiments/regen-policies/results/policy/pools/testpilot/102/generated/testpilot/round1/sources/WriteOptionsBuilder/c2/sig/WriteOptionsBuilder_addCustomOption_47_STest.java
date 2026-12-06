package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomOption_47_STest {

    @Test
    public void testAddCustomOption() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();

        // Act: add a custom option and capture the returned builder (should be the same instance)
        WriteOptionsBuilder returned = builder.addCustomOption("myKey", "myValue");

        // Assert: the builder is returned for fluent chaining
        assertSame("addCustomOption should return the same builder instance", builder, returned);

        // Build the WriteOptions and verify the custom option is present
        WriteOptions options = builder.build();

        // The custom option should be retrievable via its key
        assertEquals("Custom option value should match the one supplied",
                "myValue", options.getCustomOption("myKey"));

        // A non‑existent key should return null
        assertNull("Unknown custom option keys should return null",
                options.getCustomOption("unknownKey"));
    }
}
