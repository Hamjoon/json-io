package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#lruSize(int)}.
 */
public class ReadOptionsBuilder_lruSize_34_SDTest {

    @Test
    public void testLruSize() {
        final int expectedSize = 57;

        // Create a new builder and set the LRU size
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.lruSize(expectedSize);

        // Verify that the method returns the same builder (fluent API)
        assertSame("lruSize should return the same builder for chaining", builder, returned);

        // Build the ReadOptions instance (the concrete type is ReadOptions)
        Object readOptions = builder.build();

        // Use reflection to obtain the private lruSize field from the built options
        try {
            Field lruSizeField = readOptions.getClass().getDeclaredField("lruSize");
            lruSizeField.setAccessible(true);
            int actualSize = (int) lruSizeField.get(readOptions);
            assertEquals("The LRU size set via the builder should be stored in the options",
                         expectedSize, actualSize);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access the lruSize field on ReadOptions: " + e);
        }
    }
}
