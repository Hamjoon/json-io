package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#lruSize(int)}.
 */
public class ReadOptionsBuilder_lruSize_34_SBDTest {

    @Test
    public void testLruSize() throws Exception {
        // Create a new builder and set an initial LRU size
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.lruSize(15);

        // Verify that the internal options object holds the correct value
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("Options object should not be null", options);

        Field lruSizeField = options.getClass().getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);
        int storedLruSize = (int) lruSizeField.get(options);
        assertEquals("LRU size should be set to the value passed to lruSize()", 15, storedLruSize);

        // Verify method chaining – calling lruSize again returns the same builder
        ReadOptionsBuilder returnedBuilder = builder.lruSize(42);
        assertSame("lruSize should return the same builder instance for chaining", builder, returnedBuilder);

        // Verify that the new value overwrites the previous one
        int updatedLruSize = (int) lruSizeField.get(options);
        assertEquals("LRU size should be updated to the most recent value", 42, updatedLruSize);
    }
}
