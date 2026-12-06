package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_lruSize_33_SDTest {

    @Test
    public void testLruSize() throws Exception {
        // Create a builder and set an LRU size
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Verify that the method returns the same builder (fluent API)
        ReadOptionsBuilder returned = builder.lruSize(7);
        assertSame("lruSize should return the same builder for chaining", builder, returned);

        // Build the options and verify the size is stored correctly
        ReadOptions options = builder.build();
        int size = extractLruSize(options);
        assertEquals("LRU size should be the value supplied to lruSize()", 7, size);

        // Change the size and verify the new value is reflected
        builder.lruSize(42);
        options = builder.build();
        size = extractLruSize(options);
        assertEquals("LRU size should reflect the most recent lruSize() call", 42, size);
    }

    /**
     * Helper that extracts the LRU size from a ReadOptions instance.
     * Tries the public getter first; if it does not exist, falls back to
     * direct field access via reflection.
     */
    private static int extractLruSize(ReadOptions options) throws Exception {
        try {
            // Prefer a public getter if it exists
            return (int) options.getClass()
                                .getMethod("getLruSize")
                                .invoke(options);
        } catch (NoSuchMethodException ignored) {
            // No getter – access the private field directly
            java.lang.reflect.Field field = options.getClass()
                                                   .getDeclaredField("lruSize");
            field.setAccessible(true);
            return (int) field.get(options);
        }
    }
}
