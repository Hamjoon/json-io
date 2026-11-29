package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@link ReadOptionsBuilder#integerTypeBoth()} method.
 */
public class ReadOptionsBuilder_integerTypeBoth_27_SBDTest {

    @Test
    public void testIntegerTypeBoth() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to use BOTH integer types
        builder.integerTypeBoth();

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the internal integerType field must be set to ReadOptions.Integers.BOTH
        // Prefer the public getter if it exists; otherwise fall back to reflection.
        try {
            // If a getter is present, use it – this is the cleanest approach.
            assertEquals(ReadOptions.Integers.BOTH, options.getIntegerType());
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // No public getter – access the private field directly.
            Field integerTypeField = options.getClass().getDeclaredField("integerType");
            integerTypeField.setAccessible(true);
            Object value = integerTypeField.get(options);
            assertEquals(ReadOptions.Integers.BOTH, value);
        }
    }
}
