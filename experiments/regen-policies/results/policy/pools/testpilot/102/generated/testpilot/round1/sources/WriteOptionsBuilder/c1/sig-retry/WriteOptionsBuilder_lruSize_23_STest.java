package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Verifies that the {@code lruSize(int)} method of {@link WriteOptionsBuilder}
 * correctly stores the supplied value in the resulting {@link WriteOptions}
 * instance and that the method follows the fluent‑API contract.
 */
public class WriteOptionsBuilder_lruSize_23_STest {

    @Test
    public void testLruSize() throws Exception {
        // Arrange: create a fresh builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: set the LRU size and capture the returned builder
        WriteOptionsBuilder returned = builder.lruSize(57);

        // Assert 1: the method should return the same builder instance (fluent API)
        assertSame("lruSize should return the same builder instance", builder, returned);

        // Build the WriteOptions object that actually holds the configuration
        WriteOptions options = builder.build();

        // Assert 2: the internal lruSize field of WriteOptions must be set to the supplied value
        Field lruField = WriteOptions.class.getDeclaredField("lruSize");
        lruField.setAccessible(true);
        int actualSize = (int) lruField.get(options);
        assertEquals("lruSize field should be set to the provided value", 57, actualSize);
    }
}
