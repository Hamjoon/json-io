package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_lruSize_33_SDTest {

    @Test
    public void testLruSize() {
        // Arrange: create a builder and define the expected LRU size
        int expectedLruSize = 77;
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set the LRU size and build the ReadOptions instance
        ReadOptions options = builder.lruSize(expectedLruSize).build();

        // Assert: the built ReadOptions must report the LRU size that was set
        assertEquals("The LRU size set via the builder should be reflected in the built ReadOptions",
                     expectedLruSize, options.getLruSize());
    }
}
