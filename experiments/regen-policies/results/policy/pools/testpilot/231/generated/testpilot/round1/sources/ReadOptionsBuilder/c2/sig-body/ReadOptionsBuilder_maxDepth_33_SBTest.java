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

        // Act: set a specific maxDepth value
        int expectedDepth = 7;
        builder.maxDepth(expectedDepth);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsInstance = optionsField.get(builder);

        // The 'options' object holds a field named 'maxDepth'
        Field maxDepthField = optionsInstance.getClass().getDeclaredField("maxDepth");
        maxDepthField.setAccessible(true);
        int actualDepth = (int) maxDepthField.get(optionsInstance);

        // Assert: the maxDepth stored in the builder matches the value we set
        assertEquals("ReadOptionsBuilder should store the supplied maxDepth", expectedDepth, actualDepth);
    }
}
