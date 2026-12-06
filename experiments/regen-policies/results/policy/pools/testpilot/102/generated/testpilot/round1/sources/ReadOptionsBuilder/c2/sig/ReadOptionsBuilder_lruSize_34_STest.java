package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#lruSize(int)}.
 */
public class ReadOptionsBuilder_lruSize_34_STest {

    @Test
    public void testLruSize() throws Exception {
        // Create a new builder and set an initial LRU size.
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Verify that the fluent API returns the same builder instance.
        ReadOptionsBuilder returned = builder.lruSize(5);
        assertSame("lruSize should return the same builder instance for chaining", builder, returned);

        // Change the LRU size to a distinct value.
        builder.lruSize(123);

        // Build the ReadOptions instance.
        Object readOptions = builder.build();   // the concrete type is ReadOptions, but we keep it generic

        // Use reflection to read the private 'lruSize' field from the built options.
        Field lruSizeField = readOptions.getClass().getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);
        int actualLruSize = (int) lruSizeField.get(readOptions);

        // Assert that the LRU size set via the builder is correctly stored.
        assertEquals("The LRU size set via the builder should be reflected in the built ReadOptions",
                     123, actualLruSize);
    }
}
