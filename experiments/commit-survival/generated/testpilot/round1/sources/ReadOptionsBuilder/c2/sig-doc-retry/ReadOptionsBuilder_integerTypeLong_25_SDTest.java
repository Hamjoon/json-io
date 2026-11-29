package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeLong_25_SDTest {

    @Test
    public void testIntegerTypeLong() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to treat integers as Longs
        builder.integerTypeLong();

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the integer type stored in the options must be Long.class
        // The ReadOptions class does not expose a public getter for the integer type,
        // so we obtain it via reflection.
        Field integerTypeField = options.getClass().getDeclaredField("integerType");
        integerTypeField.setAccessible(true);
        Class<?> integerType = (Class<?>) integerTypeField.get(options);

        assertEquals("integerTypeLong() should configure the integer type to Long",
                     Long.class, integerType);
    }
}
