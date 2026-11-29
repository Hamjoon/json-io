package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomOption_45_STest {

    @Test
    public void testAddCustomOption() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add a custom option and capture the returned builder (should be the same instance)
        ReadOptionsBuilder returned = builder.addCustomOption("myKey", "myValue");

        // Assert: the builder returned is the same instance (fluent API)
        assertSame("addCustomOption should return the same builder instance for chaining", builder, returned);

        // Build the ReadOptions object
        ReadOptions options = builder.build();

        // Verify the custom option via the public API (no reflection needed)
        Object value = options.getCustomOption("myKey");
        assertNotNull("Custom option should be present", value);
        assertEquals("Custom option value should match the one supplied", "myValue", value);
    }
}
