package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.math.BigInteger;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBigInteger_27_SDTest {

    /**
     * Retrieves the integer type configured in a {@link ReadOptions} instance via reflection.
     *
     * @param options the {@code ReadOptions} instance
     * @return the {@code Class} that represents the integer type, or {@code null} if the field is not set
     * @throws RuntimeException if reflection fails
     */
    private static Class<?> getIntegerType(ReadOptions options) {
        try {
            Field field = ReadOptions.class.getDeclaredField("integerType");
            field.setAccessible(true);
            return (Class<?>) field.get(options);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to access integerType field in ReadOptions", e);
        }
    }

    @Test
    public void testIntegerTypeBigInteger() {
        // Build default options and verify the integer type is NOT BigInteger
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        Class<?> defaultIntType = getIntegerType(defaultOptions);
        assertNotEquals("Default integer type should not be BigInteger",
                BigInteger.class, defaultIntType);

        // Build options with integerTypeBigInteger() and verify the integer type IS BigInteger
        ReadOptions bigIntOptions = new ReadOptionsBuilder()
                .integerTypeBigInteger()
                .build();

        Class<?> bigIntType = getIntegerType(bigIntOptions);
        assertEquals("integerTypeBigInteger() should configure the integer type to BigInteger",
                BigInteger.class, bigIntType);
    }
}
