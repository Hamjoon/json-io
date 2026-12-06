package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_lruSize_34_STest {

    @Test
    public void testLruSize() {
        // Arrange: define the LRU size we want to set
        final int expectedLruSize = 42;

        // Act: build a ReadOptions instance with the specified LRU size
        ReadOptions options = new ReadOptionsBuilder()
                .lruSize(expectedLruSize)
                .build();

        // Assert: the resulting ReadOptions reports the same LRU size
        assertEquals("The LRU size set via the builder should be reflected in the built ReadOptions",
                expectedLruSize, options.getLruSize());
    }
}
