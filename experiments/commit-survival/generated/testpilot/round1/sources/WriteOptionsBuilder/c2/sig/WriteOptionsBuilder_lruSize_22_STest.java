package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_lruSize_22_STest {

    @Test
    public void testLruSize() {
        // Arrange: create a builder and set a specific LRU size
        int expectedSize = 57;
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder()
                                                          .lruSize(expectedSize);

        // Act: build the WriteOptions instance
        WriteOptions options = builder.build();

        // Assert: the LRU size in the resulting options matches the value supplied
        assertEquals("The LRU size should be set to the value provided to the builder",
                     expectedSize, options.getLruSize());
    }
}
