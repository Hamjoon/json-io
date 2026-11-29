package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_lruSize_22_SDTest {

    @Test
    public void testLruSize() throws Exception {
        // Arrange – choose a non‑default size
        final int expectedSize = 57;

        // Act – create a builder, set the LRU size and build the options
        WriteOptionsBuilder builder = new WriteOptionsBuilder();          // <-- use public constructor
        WriteOptionsBuilder returned = builder.lruSize(expectedSize);
        WriteOptions options = builder.build();

        // Assert – the builder should be returned for fluent chaining
        assertSame("lruSize should return the same builder instance for chaining", builder, returned);

        // Assert – the resulting WriteOptions must contain the size we set.
        // The field is private; use reflection to read it.
        Field lruField = options.getClass().getDeclaredField("lruSize");
        lruField.setAccessible(true);
        int actualSize = (int) lruField.get(options);
        assertEquals("WriteOptions should carry the LRU size supplied via the builder",
                     expectedSize, actualSize);
    }
}
