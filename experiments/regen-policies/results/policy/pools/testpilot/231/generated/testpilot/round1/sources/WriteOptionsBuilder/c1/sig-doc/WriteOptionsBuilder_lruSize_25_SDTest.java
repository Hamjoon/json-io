package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_lruSize_25_SDTest {

    @Test
    public void testLruSize() {
        // Arrange: create a builder and define a custom LRU size
        int expectedSize = 1234;
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: set the LRU size and build the WriteOptions instance
        WriteOptions options = builder.lruSize(expectedSize).build();

        // Assert: the resulting WriteOptions must contain the size we set
        assertEquals("The LRU size set via WriteOptionsBuilder.lruSize(int) should be reflected in the built WriteOptions",
                     expectedSize, options.getLruSize());
    }
}
