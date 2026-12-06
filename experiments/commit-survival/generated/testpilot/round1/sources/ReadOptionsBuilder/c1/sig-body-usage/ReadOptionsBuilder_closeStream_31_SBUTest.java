package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_31_SBUTest {

    @Test
    public void testCloseStream() throws Exception {
        // Arrange: create a builder and set closeStream to true
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.closeStream(true);

        // Act: obtain the internal options object via reflection
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Assert: the options object must have a boolean field named "closeStream" set to true
        assertNotNull("The internal options object should not be null", options);
        Field closeStreamField = options.getClass().getDeclaredField("closeStream");
        closeStreamField.setAccessible(true);
        boolean closeStreamValue = (boolean) closeStreamField.get(options);
        assertTrue("closeStream should be true after calling closeStream(true)", closeStreamValue);
    }
}
