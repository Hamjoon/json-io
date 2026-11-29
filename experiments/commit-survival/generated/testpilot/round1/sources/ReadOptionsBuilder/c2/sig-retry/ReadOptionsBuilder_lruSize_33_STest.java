package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_lruSize_33_STest {

    @Test
    public void testLruSize() {
        // Arrange
        int expectedSize = 17;
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act
        ReadOptionsBuilder returned = builder.lruSize(expectedSize);

        // Assert that the builder returns itself (fluent API)
        assertSame("lruSize should return the same builder instance", builder, returned);

        // Build the ReadOptions and verify that the lruSize was propagated correctly
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);

        // The ReadOptions class exposes the configured LRU size via a getter.
        // If the getter name changes in future versions, adjust the reflection accordingly.
        int actualSize = options.getLruSize();
        assertEquals("ReadOptions should contain the LRU size set via the builder",
                     expectedSize, actualSize);
    }
}
