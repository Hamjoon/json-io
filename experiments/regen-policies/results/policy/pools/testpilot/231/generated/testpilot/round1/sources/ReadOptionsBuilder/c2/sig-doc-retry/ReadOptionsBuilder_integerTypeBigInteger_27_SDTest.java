package com.cedarsoftware.io;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBigInteger_27_SDTest {

    @Test
    public void testIntegerTypeBigInteger() throws Exception {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to use BigInteger for integer values and build the options
        builder.integerTypeBigInteger();
        ReadOptions options = builder.build();

        // Assert: the builder must have stored java.math.BigInteger as the integer type
        assertNotNull("ReadOptions should not be null", options);

        // Use reflection to read the private 'integerType' field from the builder
        Field integerTypeField = builder.getClass().getDeclaredField("integerType");
        integerTypeField.setAccessible(true);
        Class<?> integerType = (Class<?>) integerTypeField.get(builder);

        assertEquals("Integer type should be BigInteger",
                java.math.BigInteger.class,
                integerType);
    }
}
