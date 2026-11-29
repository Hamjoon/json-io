package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_lruSize_34_STest {

    @Test
    public void testLruSize() {
        // Arrange
        int expectedLruSize = 57;
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act
        ReadOptionsBuilder returnedBuilder = builder.lruSize(expectedLruSize);
        ReadOptions options = builder.build();

        // Assert
        // The builder should return itself for fluent chaining
        assertSame("lruSize should return the same builder instance", builder, returnedBuilder);
        // The built ReadOptions must contain the LRU size we set
        assertEquals("ReadOptions should expose the configured LRU size",
                     expectedLruSize, options.getLruSize());
    }
}
