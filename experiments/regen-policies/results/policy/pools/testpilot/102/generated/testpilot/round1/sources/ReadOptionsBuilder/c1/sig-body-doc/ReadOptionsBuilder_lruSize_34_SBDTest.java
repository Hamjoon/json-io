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
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set the LRU size and build the options object
        int expectedSize = 57;
        Object readOptions = builder.lruSize(expectedSize).build();

        // Assert: the returned object contains the expected lruSize value
        // The ReadOptions class does not expose a public getter for lruSize,
        // so we use reflection to read the private field.
        Field lruSizeField = readOptions.getClass().getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);
        int actualSize = (int) lruSizeField.get(readOptions);

        assertEquals("The lruSize set via the builder should be stored in the built options",
                     expectedSize, actualSize);

        // Additionally verify that the builder itself is returned for chaining
        ReadOptionsBuilder returnedBuilder = builder.lruSize(10);
        assertSame("lruSize should return the same builder instance for chaining",
                   builder, returnedBuilder);
    }
}
