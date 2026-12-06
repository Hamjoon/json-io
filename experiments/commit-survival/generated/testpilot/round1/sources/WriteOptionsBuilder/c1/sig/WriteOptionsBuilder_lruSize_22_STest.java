package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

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

        // Assert – use reflection to read the private lruSize field from WriteOptions
        try {
            Field lruSizeField = WriteOptions.class.getDeclaredField("lruSize");
            lruSizeField.setAccessible(true);
            int actualSize = (int) lruSizeField.get(options);
            assertEquals("The lruSize set via the builder should be reflected in the built WriteOptions",
                         expectedSize, actualSize);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Failed to access lruSize field on WriteOptions: " + e);
        }
    }
}
