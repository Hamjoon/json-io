package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_lruSize_33_STest {

    @Test
    public void testLruSize() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set the LRU size and capture the returned builder (fluent API)
        ReadOptionsBuilder returned = builder.lruSize(57);

        // Assert: the method should return the same builder instance (fluent)
        assertSame("lruSize should return the same builder instance", builder, returned);

        // Build the ReadOptions and verify that the LRU size was recorded correctly
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);
        assertEquals("LRU size should be set to the value supplied to the builder",
                     57, options.getLruSize());
    }
}
