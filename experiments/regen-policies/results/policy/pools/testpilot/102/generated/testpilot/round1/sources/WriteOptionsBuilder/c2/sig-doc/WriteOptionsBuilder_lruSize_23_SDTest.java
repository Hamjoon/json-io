package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#lruSize(int)}.
 */
public class WriteOptionsBuilder_lruSize_23_SDTest {

    @Test
    public void testLruSize() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: set the LRU size and capture the returned builder for chaining verification
        WriteOptionsBuilder returned = builder.lruSize(57);

        // Assert: the method returns the same builder instance (fluent API)
        assertSame("lruSize should return the same builder for chaining", builder, returned);

        // Build the WriteOptions instance
        Object writeOptions = builder.build();

        // Use reflection to read the private 'lruSize' field from the WriteOptions object
        Field lruSizeField = writeOptions.getClass().getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);
        int actualSize = (int) lruSizeField.get(writeOptions);

        // Verify that the size we set is stored correctly
        assertEquals("The LRU size stored in WriteOptions should match the value supplied to lruSize()", 
                     57, actualSize);
    }
}
