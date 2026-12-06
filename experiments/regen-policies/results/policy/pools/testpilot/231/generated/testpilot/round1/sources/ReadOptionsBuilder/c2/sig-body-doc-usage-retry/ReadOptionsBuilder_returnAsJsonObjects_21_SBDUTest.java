package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

/**
 * Tests that {@link ReadOptionsBuilder#returnAsJsonObjects()} correctly configures the
 * {@link ReadOptions} instance to use {@link ReadOptions.ReturnType#JSON_OBJECTS}.
 */
public class ReadOptionsBuilder_returnAsJsonObjects_21_SBDUTest {

    @Test
    public void testReturnAsJsonObjects() throws Exception {
        // Build a ReadOptions instance with the JSON_OBJECTS return type enabled
        ReadOptions options = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        // Use reflection to obtain the return type (the getter may not be public in some versions)
        Method getReturnTypeMethod = options.getClass().getMethod("getReturnType");
        Object returnType = getReturnTypeMethod.invoke(options);

        // Verify that the return type is set to JSON_OBJECTS
        assertEquals("Return type should be JSON_OBJECTS after calling returnAsJsonObjects()",
                ReadOptions.ReturnType.JSON_OBJECTS,
                returnType);
    }
}
