package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for {@link WriteOptionsBuilder#lruSize(int)}.
 */
public class WriteOptionsBuilder_lruSize_22_STest {

    @Test
    public void testLruSize() {
        // Arrange
        int expectedSize = 42;
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act
        builder.lruSize(expectedSize);
        WriteOptions options = builder.build();

        // Assert – use the public accessor on WriteOptions (if present) to verify the value
        int actualSize = options.getLruSize();   // WriteOptions exposes the LRU size via a getter
        assertEquals(
                "The lruSize set via the builder should be reflected in the built WriteOptions",
                expectedSize,
                actualSize
        );
    }
}
