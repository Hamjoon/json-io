package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SBDTest {

    @Test
    public void testReturnAsJsonObjects() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to return JSON objects and build the options
        ReadOptions options = builder.returnAsJsonObjects().build();

        // Assert: the resulting ReadOptions must have its return type set to JSON_OBJECTS.
        // The ReadOptions class in the current version does not expose a public
        // getReturnType() method, so we obtain the value via reflection.
        Object returnType = null;

        // First try to access a private field named "returnType"
        try {
            Field field = ReadOptions.class.getDeclaredField("returnType");
            field.setAccessible(true);
            returnType = field.get(options);
        } catch (NoSuchFieldException ignored) {
            // If the field does not exist, fall back to a public getter (if any)
            try {
                Method getter = ReadOptions.class.getMethod("getReturnType");
                returnType = getter.invoke(options);
            } catch (NoSuchMethodException e) {
                fail("Unable to determine the return type of ReadOptions – neither a field nor a getter is available.");
            }
        }

        assertEquals("Return type should be JSON_OBJECTS after invoking returnAsJsonObjects()",
                ReadOptions.ReturnType.JSON_OBJECTS,
                returnType);
    }
}
