package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_lruSize_34_SDTest {

    @Test
    public void testLruSize() throws Exception {
        // Arrange: create a builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set the LRU size and build the options
        int expectedSize = 42;
        ReadOptionsBuilder returnedBuilder = builder.lruSize(expectedSize);
        ReadOptions options = builder.build();

        // Assert 1: the builder returns itself for fluent chaining
        assertSame("lruSize should return the same builder instance for chaining", builder, returnedBuilder);

        // Assert 2: the built ReadOptions contains the expected LRU size.
        // ReadOptions does not expose a public getter for the LRU size, so we use reflection.
        // The actual field name in ReadOptions is "lruCacheSize".
        Field lruSizeField = ReadOptions.class.getDeclaredField("lruCacheSize");
        lruSizeField.setAccessible(true);
        int actualSize = (int) lruSizeField.get(options);
        assertEquals("ReadOptions should contain the LRU size set via the builder", expectedSize, actualSize);
    }
}
