package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.math.BigInteger;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBigInteger_27_SDTest {

    @Test
    public void testIntegerTypeBigInteger() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to use BigInteger for integer values and build the options
        ReadOptions options = builder.integerTypeBigInteger().build();

        // Assert: the integer type in the resulting ReadOptions must be BigInteger.class
        assertNotNull("ReadOptions should not be null", options);

        // ReadOptions does not expose a public getter for the integer type in the current version.
        // Use reflection to obtain the private field value.
        Field integerTypeField = ReadOptions.class.getDeclaredField("integerType");
        integerTypeField.setAccessible(true);
        Class<?> integerType = (Class<?>) integerTypeField.get(options);

        assertEquals("Integer type should be set to BigInteger",
                     BigInteger.class,
                     integerType);
    }
}
