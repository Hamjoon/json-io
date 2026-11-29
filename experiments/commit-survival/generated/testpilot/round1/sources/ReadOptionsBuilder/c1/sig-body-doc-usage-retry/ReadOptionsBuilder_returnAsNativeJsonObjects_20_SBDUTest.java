package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsNativeJsonObjects_20_SBDUTest {

    @Test
    public void testReturnAsNativeJsonObjects() {
        // Arrange: create a builder and enable native JSON object return type
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .returnAsNativeJsonObjects();

        // Act: build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the return type exposed by the public API must be JSON_OBJECTS
        assertNotNull("ReadOptions instance should not be null", options);
        assertEquals("Return type should be JSON_OBJECTS",
                ReadOptions.ReturnType.JSON_OBJECTS,
                options.getReturnType());
    }
}
