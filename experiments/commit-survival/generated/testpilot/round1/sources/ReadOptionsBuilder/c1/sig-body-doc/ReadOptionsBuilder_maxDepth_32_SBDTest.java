package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ReadOptionsBuilder_maxDepth_32_SBDTest {

    @Test
    public void testMaxDepth() throws Exception {
        // Arrange – create a builder and set a specific maxDepth
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        int expectedDepth = 7;
        builder.maxDepth(expectedDepth);

        // Act – build the ReadOptions instance
        Object readOptions = builder.build();   // the concrete type is com.cedarsoftware.io.ReadOptions

        // Assert – the internal maxDepth field must contain the value we set
        Field maxDepthField = readOptions.getClass().getDeclaredField("maxDepth");
        maxDepthField.setAccessible(true);
        int actualDepth = (int) maxDepthField.get(readOptions);
        assertEquals("ReadOptions.maxDepth should reflect the value supplied to the builder",
                     expectedDepth, actualDepth);

        // Additional sanity check: chaining overwrites the previous value
        int newDepth = 3;
        builder.maxDepth(newDepth);
        Object readOptions2 = builder.build();
        Field maxDepthField2 = readOptions2.getClass().getDeclaredField("maxDepth");
        maxDepthField2.setAccessible(true);
        int actualDepth2 = (int) maxDepthField2.get(readOptions2);
        assertEquals("Chaining maxDepth should replace the earlier value", newDepth, actualDepth2);
    }
}
