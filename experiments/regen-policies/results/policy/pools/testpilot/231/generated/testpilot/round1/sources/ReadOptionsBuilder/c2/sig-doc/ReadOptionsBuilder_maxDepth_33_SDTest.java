package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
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

        // Use reflection to verify the internal field was updated
        Field maxDepthField = ReadOptionsBuilder.class.getDeclaredField("maxDepth");
        maxDepthField.setAccessible(true);
        int actualMaxDepth = (int) maxDepthField.get(builder);

        assertEquals("maxDepth field should be set to the supplied value", 7, actualMaxDepth);
    }
}
