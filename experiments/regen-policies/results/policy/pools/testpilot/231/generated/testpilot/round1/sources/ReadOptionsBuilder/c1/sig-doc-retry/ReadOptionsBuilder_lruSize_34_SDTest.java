package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_lruSize_34_SDTest {

    @Test
    public void testLruSize() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        int expectedSize = 57;

        // Act
        ReadOptionsBuilder returned = builder.lruSize(expectedSize);

        // Assert that the builder returns itself for fluent chaining
        assertSame("lruSize should return the same builder instance for chaining", builder, returned);

        // Build the ReadOptions instance and verify that the lruSize was propagated correctly
        ReadOptions options = builder.build();

        // Use reflection to obtain the internal lruSize field from the ReadOptions object
        Field lruSizeField = ReadOptions.class.getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);
        int actualSize = (int) lruSizeField.get(options);

        assertEquals("The lruSize field should be set to the value supplied to lruSize()", expectedSize, actualSize);
    }
}
