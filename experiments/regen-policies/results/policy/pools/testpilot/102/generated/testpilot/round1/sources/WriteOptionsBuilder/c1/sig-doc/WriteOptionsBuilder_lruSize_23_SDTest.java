package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link WriteOptionsBuilder#lruSize(int)}.
 */
public class WriteOptionsBuilder_lruSize_23_SDTest {

    @Test
    public void testLruSize() {
        // Arrange: choose a specific LRU cache size
        final int expectedSize = 57;

        // Act: build a WriteOptions instance with the desired LRU size
        WriteOptions options = WriteOptionsBuilder.builder()
                                                  .lruSize(expectedSize)
                                                  .build();

        // Assert: the resulting WriteOptions reports the same LRU size
        assertNotNull("WriteOptions should not be null", options);
        assertThat("LRU size should be set to the value supplied to the builder",
                   options.getLruSize(), Matchers.is(expectedSize));
    }
}
