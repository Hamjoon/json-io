package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJavaObjects_22_SBDTest {

    @Test
    public void testReturnAsJavaObjects() {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to return Java objects
        builder.returnAsJavaObjects();

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the return type should be JAVA_OBJECTS
        assertEquals(ReadOptions.ReturnType.JAVA_OBJECTS, options.getReturnType());
    }
}
