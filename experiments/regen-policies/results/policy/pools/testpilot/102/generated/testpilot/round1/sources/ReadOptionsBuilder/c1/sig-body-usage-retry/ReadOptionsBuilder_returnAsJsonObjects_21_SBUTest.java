package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SBUTest {

    @Test
    public void testReturnAsJsonObjects() throws Exception {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to return JSON objects and build the options
        ReadOptions options = builder.returnAsJsonObjects().build();

        // Assert: the return type should be JSON_OBJECTS
        assertNotNull("ReadOptions should not be null", options);

        // Use reflection to obtain the return type (the getter may not be public in some versions)
        Method getReturnTypeMethod = options.getClass().getMethod("getReturnType");
        Object returnType = getReturnTypeMethod.invoke(options);

        assertEquals("Return type should be JSON_OBJECTS",
                ReadOptions.ReturnType.JSON_OBJECTS,
                returnType);
    }
}
