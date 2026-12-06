package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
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

        // Use reflection to verify that the internal lruSize field was set correctly
        Field lruSizeField = ReadOptionsBuilder.class.getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);
        int actualSize = (int) lruSizeField.get(builder);

        assertEquals("The lruSize field should be set to the value supplied to lruSize()", expectedSize, actualSize);
    }
}
