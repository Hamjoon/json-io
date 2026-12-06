package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_lruSize_34_SBDTest {

    @Test
    public void testLruSize() throws Exception {
        // Arrange: create a builder and set a specific LRU size
        int expectedLruSize = 57;
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the lruSize method
        builder.lruSize(expectedLruSize);
        // Build the ReadOptions instance (the concrete type is package‑private)
        Object readOptions = builder.build();

        // Assert: the internal lruSize field of the built options matches the value we set
        Field lruSizeField = readOptions.getClass().getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);
        int actualLruSize = (int) lruSizeField.get(readOptions);

        assertEquals("The lruSize set via the builder should be stored in the resulting ReadOptions",
                     expectedLruSize, actualLruSize);
    }
}
