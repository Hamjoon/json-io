package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#maxDepth(int)}.
 */
public class ReadOptionsBuilder_maxDepth_33_SBDTest {

    @Test
    public void testMaxDepth() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set a specific maxDepth and capture the returned builder for fluency check
        ReadOptionsBuilder returned = builder.maxDepth(7);

        // Assert: the method returns the same builder instance (fluent API)
        assertSame("maxDepth should return the same builder instance for chaining", builder, returned);

        // Use reflection to inspect the internal options object where the value is stored
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("Internal options object should not be null after calling maxDepth", options);

        // The options object should have a field named 'maxDepth' holding the value we set
        Field maxDepthField = options.getClass().getDeclaredField("maxDepth");
        maxDepthField.setAccessible(true);
        int actualMaxDepth = (int) maxDepthField.get(options);

        // Verify that the maxDepth value was correctly stored
        assertEquals("maxDepth should be set to the value passed to the builder", 7, actualMaxDepth);
    }
}
