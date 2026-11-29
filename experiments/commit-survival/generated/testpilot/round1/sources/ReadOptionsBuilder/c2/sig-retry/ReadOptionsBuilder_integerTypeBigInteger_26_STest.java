package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.math.BigInteger;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBigInteger_26_STest {

    @Test
    public void testIntegerTypeBigInteger() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to use BigInteger for integer values and build the options
        ReadOptions options = builder.integerTypeBigInteger().build();

        // Assert: the resulting ReadOptions reports BigInteger as the integer type.
        // The ReadOptions class does not expose a public getter for the integer type,
        // so we obtain the value via reflection.
        assertNotNull("ReadOptions should not be null", options);

        Field integerTypeField = options.getClass().getDeclaredField("integerType");
        integerTypeField.setAccessible(true);
        Class<?> integerType = (Class<?>) integerTypeField.get(options);

        assertEquals("Integer type should be set to BigInteger",
                     BigInteger.class,
                     integerType);
    }
}
