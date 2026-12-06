package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_maxDepth_33_SBTest {

    @Test
    public void testMaxDepth() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set a specific maxDepth and capture the returned builder
        ReadOptionsBuilder returned = builder.maxDepth(7);

        // Assert: the method should return the same builder instance (fluent API)
        assertSame("maxDepth should return the same builder instance", builder, returned);

        // Use reflection to obtain the internal ReadOptions instance
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("Internal options object should not be null", options);

        // Verify that the maxDepth field inside the options object was set correctly
        Field maxDepthField = options.getClass().getDeclaredField("maxDepth");
        maxDepthField.setAccessible(true);
        int actualMaxDepth = (int) maxDepthField.get(options);
        assertEquals("maxDepth should be set to the value supplied to the builder", 7, actualMaxDepth);
    }
}
