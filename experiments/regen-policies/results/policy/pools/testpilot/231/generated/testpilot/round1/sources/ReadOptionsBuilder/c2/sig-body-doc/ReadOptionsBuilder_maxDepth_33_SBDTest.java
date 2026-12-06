package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_maxDepth_33_SBDTest {

    @Test
    public void testMaxDepth() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set maxDepth to a specific value and capture the returned builder
        ReadOptionsBuilder returned = builder.maxDepth(7);

        // Assert: the method should return the same builder instance (fluent API)
        assertSame("maxDepth should return the same builder instance", builder, returned);

        // Use reflection to access the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object should have a 'maxDepth' field; retrieve it via reflection
        Field maxDepthField = options.getClass().getDeclaredField("maxDepth");
        maxDepthField.setAccessible(true);
        int actualMaxDepth = (int) maxDepthField.get(options);

        // Verify that the maxDepth was correctly set
        assertEquals("maxDepth should be set to the value provided to the builder", 7, actualMaxDepth);
    }
}
