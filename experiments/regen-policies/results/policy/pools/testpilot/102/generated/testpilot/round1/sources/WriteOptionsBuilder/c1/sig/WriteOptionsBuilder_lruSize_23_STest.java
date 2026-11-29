package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_lruSize_23_STest {

    @Test
    public void testLruSize() throws Exception {
        // Arrange: create a fresh builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: set the LRU size and capture the returned builder
        WriteOptionsBuilder returned = builder.lruSize(57);

        // Assert 1: the method should return the same builder instance (fluent API)
        assertSame("lruSize should return the same builder instance", builder, returned);

        // Assert 2: the internal lruSize field must be set to the supplied value
        Field lruField = WriteOptionsBuilder.class.getDeclaredField("lruSize");
        lruField.setAccessible(true);
        int actualSize = (int) lruField.get(builder);
        assertEquals("lruSize field should be set to the provided value", 57, actualSize);
    }
}
