package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_lruSize_25_SDTest {

    @Test
    public void testLruSize() throws Exception {
        // Arrange: create a builder and define the expected LRU size
        int expectedSize = 57;
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: set the LRU size and build the WriteOptions instance
        WriteOptions options = builder.lruSize(expectedSize).build();

        // Assert: the private field 'lruSize' inside WriteOptions must contain the value we set
        Field lruSizeField = WriteOptions.class.getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);
        int actualSize = (int) lruSizeField.get(options);

        assertEquals("The LRU size set via WriteOptionsBuilder.lruSize(int) should be stored in WriteOptions",
                     expectedSize, actualSize);
    }
}
