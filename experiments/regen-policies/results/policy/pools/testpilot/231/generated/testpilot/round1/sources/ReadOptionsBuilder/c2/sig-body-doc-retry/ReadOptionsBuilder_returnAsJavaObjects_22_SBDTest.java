package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJavaObjects_22_SBDTest {

    @Test
    public void testReturnAsJavaObjects() {
        // Arrange: create a builder and configure it to return Java objects
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .returnAsJavaObjects();

        // Act: build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the configured return type must be JAVA_OBJECTS.
        // The ReadOptions class now exposes a public accessor for the return type.
        ReadOptions.ReturnType actual = options.getReturnType();

        assertEquals("ReadOptions should be configured to return Java objects",
                ReadOptions.ReturnType.JAVA_OBJECTS, actual);
    }
}
