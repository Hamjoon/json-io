package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#lruSize(int)}.
 */
public class WriteOptionsBuilder_lruSize_22_SDTest {

    @Test
    public void testLruSize() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: set the LRU cache size
        WriteOptionsBuilder returned = builder.lruSize(256);

        // Assert 1: the method returns the same builder instance (fluent API)
        assertSame("lruSize should return the same builder instance", builder, returned);

        // Build the WriteOptions instance to inspect the configured value
        WriteOptions options = builder.build();

        // Assert 2: the internal LRU size is set to the supplied value.
        // The field name may differ between library versions, so we try the
        // most likely candidates via reflection.
        int actualSize;
        try {
            Field f = WriteOptions.class.getDeclaredField("lruSize");
            f.setAccessible(true);
            actualSize = (int) f.get(options);
        } catch (NoSuchFieldException e) {
            // Fallback for older/newer versions where the field is named differently
            Field f = WriteOptions.class.getDeclaredField("lruCacheSize");
            f.setAccessible(true);
            actualSize = (int) f.get(options);
        }

        assertEquals("lruSize field should be set to the value passed to lruSize()", 256, actualSize);
    }
}
