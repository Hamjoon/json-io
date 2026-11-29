package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointDouble_23_SDTest {

    @Test
    public void testFloatPointDouble() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable the float‑point‑as‑double option
        builder.floatPointDouble();
        ReadOptions options = builder.build();

        // Assert: the built ReadOptions reports that the option is enabled.
        // Use reflection to obtain the flag, avoiding dependence on a specific getter name.
        Field flagField = options.getClass().getDeclaredField("floatPointDouble");
        flagField.setAccessible(true);
        boolean isFloatPointDouble = (Boolean) flagField.get(options);

        assertTrue("floatPointDouble() should configure the builder to treat floating‑point numbers as Double",
                isFloatPointDouble);
    }
}
