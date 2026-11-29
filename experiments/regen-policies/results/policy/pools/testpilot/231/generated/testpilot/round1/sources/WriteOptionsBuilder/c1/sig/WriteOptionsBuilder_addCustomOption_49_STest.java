package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomOption_49_STest {

    @Test
    public void testAddCustomOption() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add a custom option and capture the returned builder (should be the same instance)
        WriteOptionsBuilder returnedBuilder = builder.addCustomOption("myCustomKey", "myCustomValue");

        // Assert: the builder returns itself for fluent chaining
        assertSame("addCustomOption should return the same builder instance for chaining", builder, returnedBuilder);

        // Build the WriteOptions instance
        WriteOptions options = builder.build();

        // Verify that the custom option is present and has the expected value
        Object retrieved = options.getCustomOption("myCustomKey");
        assertNotNull("Custom option should be stored and retrievable", retrieved);
        assertEquals("Custom option value should match the one supplied", "myCustomValue", retrieved);
    }
}
