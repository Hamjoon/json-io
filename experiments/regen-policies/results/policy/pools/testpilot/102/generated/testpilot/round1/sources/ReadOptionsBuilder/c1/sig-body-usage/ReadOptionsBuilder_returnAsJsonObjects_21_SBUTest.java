package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SBUTest {

    @Test
    public void testReturnAsJsonObjects() {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to return JSON objects and build the options
        ReadOptions options = builder.returnAsJsonObjects().build();

        // Assert: the return type should be JSON_OBJECTS
        assertNotNull("ReadOptions should not be null", options);
        assertEquals("Return type should be JSON_OBJECTS",
                ReadOptions.ReturnType.JSON_OBJECTS,
                options.getReturnType());
    }
}
