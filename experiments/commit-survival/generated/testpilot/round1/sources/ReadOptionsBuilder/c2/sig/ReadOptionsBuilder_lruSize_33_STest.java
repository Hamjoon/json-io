package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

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

        // Verify that the internal lruSize field was set correctly
        try {
            Field lruSizeField = builder.getClass().getDeclaredField("lruSize");
            lruSizeField.setAccessible(true);
            int actualSize = (int) lruSizeField.get(builder);
            assertEquals("lruSize field should be set to the value passed to lruSize()", expectedSize, actualSize);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while accessing lruSize field: " + e);
        }
    }
}
