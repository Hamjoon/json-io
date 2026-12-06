package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.math.BigInteger;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBigInteger_27_STest {

    @Test
    public void testIntegerTypeBigInteger() throws Exception {
        // Build a ReadOptions instance with integer type set to BigInteger
        ReadOptions options = new ReadOptionsBuilder()
                .integerTypeBigInteger()
                .build();

        // Try to obtain the integer type via the public accessor, if it exists
        Class<?> integerType = null;
        try {
            // The ReadOptions class in json‑io provides a getter named getIntegerType()
            integerType = (Class<?>) ReadOptions.class.getMethod("getIntegerType").invoke(options);
        } catch (NoSuchMethodException ignored) {
            // Fallback to direct field access if the getter is not present
            Field field = ReadOptions.class.getDeclaredField("integerType");
            field.setAccessible(true);
            integerType = (Class<?>) field.get(options);
        }

        // Verify that the integer type is exactly java.math.BigInteger
        assertEquals("The integer type should be BigInteger when integerTypeBigInteger() is used",
                BigInteger.class, integerType);
    }
}
