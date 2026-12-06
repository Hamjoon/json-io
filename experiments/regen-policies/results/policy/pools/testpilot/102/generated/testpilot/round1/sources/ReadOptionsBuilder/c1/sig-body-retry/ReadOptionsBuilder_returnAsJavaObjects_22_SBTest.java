package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJavaObjects_22_SBTest {

    @Test
    public void testReturnAsJavaObjects() throws Exception {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test
        ReadOptionsBuilder returnedBuilder = builder.returnAsJavaObjects();

        // Assert: the method should return the same builder instance (fluent API)
        assertSame("returnAsJavaObjects should return the same builder instance",
                builder, returnedBuilder);

        // Build the ReadOptions to inspect its internal state
        ReadOptions options = builder.build();

        // The ReturnType is exposed via a public getter in ReadOptions.
        // Use that getter instead of reflection (the field name is not part of the public API).
        ReadOptions.ReturnType actualReturnType = options.getReturnType();

        // Verify that the return type has been set to JAVA_OBJECTS
        assertEquals("returnAsJavaObjects should set returnType to JAVA_OBJECTS",
                ReadOptions.ReturnType.JAVA_OBJECTS, actualReturnType);
    }
}
