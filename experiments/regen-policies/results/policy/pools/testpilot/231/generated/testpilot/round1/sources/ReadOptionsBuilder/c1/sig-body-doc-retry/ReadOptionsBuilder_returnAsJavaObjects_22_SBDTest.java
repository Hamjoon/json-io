package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJavaObjects_22_SBDTest {

    @Test
    public void testReturnAsJavaObjects() throws Exception {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to return Java objects
        builder.returnAsJavaObjects();

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the return type should be JAVA_OBJECTS.
        // Use reflection because ReadOptions does not expose a public getter for the return type.
        Field returnTypeField = ReadOptions.class.getDeclaredField("returnType");
        returnTypeField.setAccessible(true);
        Object actualReturnType = returnTypeField.get(options);

        assertEquals(ReadOptions.ReturnType.JAVA_OBJECTS, actualReturnType);
    }
}
