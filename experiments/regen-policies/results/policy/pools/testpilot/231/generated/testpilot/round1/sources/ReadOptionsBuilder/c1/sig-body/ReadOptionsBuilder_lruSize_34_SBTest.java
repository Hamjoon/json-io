package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#lruSize(int)}.
 */
public class ReadOptionsBuilder_lruSize_34_SBTest {

    @Test
    public void testLruSize() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set the LRU size and capture the returned builder (fluent API)
        ReadOptionsBuilder returned = builder.lruSize(256);

        // Assert: the method returns the same builder instance (fluent)
        assertSame("lruSize should return the same builder instance", builder, returned);

        // Build the options object that holds the configuration
        Object readOptions = builder.build(); // the concrete type is ReadOptions (package‑private)

        // Use reflection to read the private 'lruSize' field from the built options
        Field lruSizeField = readOptions.getClass().getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);
        int actualLruSize = (int) lruSizeField.get(readOptions);

        // Verify that the LRU size was correctly stored
        assertEquals("The LRU size should be set to the value supplied to lruSize()", 256, actualLruSize);
    }
}
