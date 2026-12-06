package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsNativeJsonObjects_20_SBDTest {

    @Test
    public void testReturnAsNativeJsonObjects() {
        // Arrange: create a builder and configure it to return native JSON objects
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.returnAsNativeJsonObjects().build();

        // Act & Assert: verify that the internal return type is set to JSON_OBJECTS
        // The ReadOptions class exposes the configured return type via getReturnType().
        assertEquals(
                "Return type should be JSON_OBJECTS when returnAsNativeJsonObjects() is used",
                ReadOptions.ReturnType.JSON_OBJECTS,
                options.getReturnType()
        );
    }
}
