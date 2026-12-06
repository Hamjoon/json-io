package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_lruSize_34_SDTest {

    @Test
    public void testLruSize() throws Exception {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – set the LRU size and keep the returned builder for chaining verification
        ReadOptionsBuilder returned = builder.lruSize(57);

        // Assert – the builder should be returned (fluent API)
        assertSame("lruSize should return the same builder instance for chaining", builder, returned);

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // The ReadOptions class does not expose a public getter for the LRU size,
        // so we obtain the value via reflection.
        Field lruField = options.getClass().getDeclaredField("lruSize");
        lruField.setAccessible(true);
        int actualLruSize = (int) lruField.get(options);

        // Verify that the size we set is the one stored in the resulting options object
        assertEquals("The LRU size set via the builder must be reflected in the built ReadOptions",
                57, actualLruSize);
    }
}
