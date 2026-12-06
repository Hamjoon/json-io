package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test that the {@code lruSize(int)} method on {@link WriteOptionsBuilder}
 * correctly stores the supplied value in the resulting {@link WriteOptions}
 * instance and that the method follows the fluent‑API contract.
 */
public class WriteOptionsBuilder_lruSize_25_STest {

    @Test
    public void testLruSize() throws Exception {
        // Arrange: create a fresh builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: set the LRU size to a known value
        WriteOptionsBuilder returned = builder.lruSize(42);

        // Assert: the method returns the same builder (fluent API)
        assertSame("lruSize should return the same builder instance", builder, returned);

        // Build the WriteOptions object that actually holds the configuration
        WriteOptions options = builder.build();

        // Use reflection to verify the internal field was updated in WriteOptions
        Field lruSizeField = WriteOptions.class.getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);
        int actualSize = (int) lruSizeField.get(options);

        assertEquals("The internal lruSize field should be set to the supplied value",
                     42, actualSize);
    }
}
