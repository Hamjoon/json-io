package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#lruSize(int)}.
 */
public class WriteOptionsBuilder_lruSize_25_STest {

    @Test
    public void testLruSize() throws Exception {
        // Arrange: create a builder and set a specific LRU size
        int expectedSize = 57;
        // WriteOptionsBuilder does not provide a static builder() method, use the public constructor instead
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: configure the LRU size and build the options object
        WriteOptions options = builder.lruSize(expectedSize).build();

        // Assert: the resulting WriteOptions must contain the configured LRU size
        // The field is private, so we access it via reflection.
        Field lruSizeField = WriteOptions.class.getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);
        int actualSize = (int) lruSizeField.get(options);

        assertEquals("The LRU size set via WriteOptionsBuilder should be reflected in WriteOptions",
                     expectedSize, actualSize);
    }
}
