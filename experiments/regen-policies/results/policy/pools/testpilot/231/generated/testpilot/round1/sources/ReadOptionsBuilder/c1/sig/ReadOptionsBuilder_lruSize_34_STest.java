package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_lruSize_34_STest {

    @Test
    public void testLruSize() {
        // Arrange: create a builder and define an LRU size
        int expectedLruSize = 42;
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set the LRU size and build the options
        ReadOptions options = builder.lruSize(expectedLruSize).build();

        // Assert: the built options must reflect the configured LRU size
        assertEquals("LRU size should be set to the value provided to the builder",
                     expectedLruSize, options.getLruSize());
    }
}
