package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#lruSize(int)}.
 */
public class WriteOptionsBuilder_lruSize_22_SDTest {

    @Test
    public void testLruSize() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: set the LRU cache size
        WriteOptionsBuilder returned = builder.lruSize(256);

        // Assert 1: the method returns the same builder instance (fluent API)
        assertSame("lruSize should return the same builder instance", builder, returned);

        // Assert 2: the internal field 'lruSize' is set to the supplied value
        Field lruSizeField = WriteOptionsBuilder.class.getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);
        int actualSize = (int) lruSizeField.get(builder);
        assertEquals("lruSize field should be set to the value passed to lruSize()", 256, actualSize);
    }
}
