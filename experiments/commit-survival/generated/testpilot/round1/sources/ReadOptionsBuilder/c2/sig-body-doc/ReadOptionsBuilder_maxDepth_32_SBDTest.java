package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@link ReadOptionsBuilder#maxDepth(int)} method.
 */
public class ReadOptionsBuilder_maxDepth_32_SBDTest {

    @Test
    public void testMaxDepth() throws Exception {
        // Arrange: create a builder and set a specific maxDepth value
        int expectedDepth = 7;
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test and build the options object
        ReadOptions options = builder.maxDepth(expectedDepth).build();

        // Assert: the internal maxDepth field of the resulting ReadOptions equals the value we set
        // The ReadOptions class does not expose a public getter for maxDepth, so we use reflection.
        Field maxDepthField = ReadOptions.class.getDeclaredField("maxDepth");
        maxDepthField.setAccessible(true);
        int actualDepth = (int) maxDepthField.get(options);

        assertEquals("ReadOptions.maxDepth should be set by ReadOptionsBuilder.maxDepth()", 
                     expectedDepth, actualDepth);
    }
}
