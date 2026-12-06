package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SBDTest {

    @Test
    public void testReturnAsJsonObjects() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to return JSON objects and build the options
        ReadOptions options = builder.returnAsJsonObjects().build();

        // Assert: the resulting ReadOptions must have its return type set to JSON_OBJECTS
        assertNotNull("ReadOptions should not be null", options);

        // Use reflection to obtain the private 'returnType' field (the public accessor is not available)
        Field returnTypeField = options.getClass().getDeclaredField("returnType");
        returnTypeField.setAccessible(true);
        Object returnTypeValue = returnTypeField.get(options);

        assertEquals("Return type should be JSON_OBJECTS after calling returnAsJsonObjects()",
                ReadOptions.ReturnType.JSON_OBJECTS,
                returnTypeValue);
    }
}
