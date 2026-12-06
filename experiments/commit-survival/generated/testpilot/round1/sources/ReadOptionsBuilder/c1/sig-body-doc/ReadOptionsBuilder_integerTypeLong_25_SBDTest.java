package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeLong_25_SBDTest {

    @Test
    public void testIntegerTypeLong() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to use LONG for integer values
        builder.integerTypeLong();
        ReadOptions options = builder.build();

        // Assert: the internal integerType field must be set to LONG.
        // Prefer the public API if available; otherwise fall back to reflection.
        ReadOptions.Integers expected = ReadOptions.Integers.LONG;

        // Try the public getter first (if it exists)
        try {
            // If a getter is present, use it.
            java.lang.reflect.Method getter = options.getClass().getMethod("getIntegerType");
            Object actual = getter.invoke(options);
            assertEquals("Integer type should be LONG via getter", expected, actual);
        } catch (NoSuchMethodException e) {
            // No public getter – inspect the private field directly.
            Field field = options.getClass().getDeclaredField("integerType");
            field.setAccessible(true);
            Object actual = field.get(options);
            assertEquals("Integer type should be LONG via reflection", expected, actual);
        }
    }
}
