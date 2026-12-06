package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_maxDepth_33_SDTest {

    @Test
    public void testMaxDepth() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set the maxDepth to a known value
        ReadOptionsBuilder returned = builder.maxDepth(7);

        // Assert: the builder returns itself for fluent usage
        assertSame("maxDepth should return the same builder instance", builder, returned);

        // Build the ReadOptions instance and verify the internal maxDepth field was updated
        ReadOptions options = builder.build();

        Field maxDepthField = ReadOptions.class.getDeclaredField("maxDepth");
        maxDepthField.setAccessible(true);
        int actualMaxDepth = (int) maxDepthField.get(options);

        assertEquals("maxDepth field should be set to the supplied value", 7, actualMaxDepth);
    }
}
