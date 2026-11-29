package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests that {@link ReadOptionsBuilder#returnAsJsonObjects()} correctly sets the
 * {@link ReadOptions.ReturnType} to {@code JSON_OBJECTS} on the built {@link ReadOptions}.
 */
public class ReadOptionsBuilder_returnAsJsonObjects_21_SBDUTest {

    @Test
    public void testReturnAsJsonObjects() throws Exception {
        // Build a ReadOptions instance with the returnAsJsonObjects flag enabled
        ReadOptions options = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        // Try to obtain the return type via a public accessor if it exists
        // (Json-io 4.x provides getReturnType(), older versions may not)
        ReadOptions.ReturnType returnType;
        try {
            // Prefer the accessor method when available
            returnType = (ReadOptions.ReturnType) options.getClass()
                    .getMethod("getReturnType")
                    .invoke(options);
        } catch (NoSuchMethodException e) {
            // Fall back to reflection on the private field
            Field field = ReadOptions.class.getDeclaredField("returnType");
            field.setAccessible(true);
            returnType = (ReadOptions.ReturnType) field.get(options);
        }

        // Verify that the return type is JSON_OBJECTS as expected
        assertEquals("returnAsJsonObjects() should set ReturnType.JSON_OBJECTS",
                ReadOptions.ReturnType.JSON_OBJECTS, returnType);
    }
}
