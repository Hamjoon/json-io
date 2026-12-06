package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_lruSize_25_STest {

    @Test
    public void testLruSize() throws Exception {
        // Arrange: create a fresh builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: set the LRU size to a known value
        WriteOptionsBuilder returned = builder.lruSize(42);

        // Assert: the method returns the same builder (fluent API)
        assertSame("lruSize should return the same builder instance", builder, returned);

        // Use reflection to verify the internal field was updated
        Field lruSizeField = WriteOptionsBuilder.class.getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);
        int actualSize = (int) lruSizeField.get(builder);

        assertEquals("The internal lruSize field should be set to the supplied value", 42, actualSize);
    }
}
