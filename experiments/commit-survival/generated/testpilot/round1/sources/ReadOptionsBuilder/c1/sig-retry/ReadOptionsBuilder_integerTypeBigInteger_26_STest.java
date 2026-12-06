package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.math.BigInteger;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBigInteger_26_STest {

    @Test
    public void testIntegerTypeBigInteger() {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to use BigInteger for integer values
        builder.integerTypeBigInteger();
        ReadOptions options = builder.build();

        // Assert: the resulting ReadOptions should report BigInteger as the integer type
        assertNotNull("ReadOptions should not be null", options);

        // The ReadOptions class does not expose a public getter for the integer type,
        // so we obtain the value via reflection.
        Class<?> integerType;
        try {
            Field field = options.getClass().getDeclaredField("integerType");
            field.setAccessible(true);
            integerType = (Class<?>) field.get(options);
        } catch (Exception e) {
            throw new AssertionError("Unable to read integerType from ReadOptions", e);
        }

        assertEquals("Integer type should be set to BigInteger",
                BigInteger.class,
                integerType);
    }
}
