package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.math.BigInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBigInteger_27_SDTest {

    @Test
    public void testIntegerTypeBigInteger() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to use BigInteger for integer values and build the options
        ReadOptions options = builder.integerTypeBigInteger().build();

        // Assert: the integer type in the resulting ReadOptions must be BigInteger.class
        assertNotNull("ReadOptions should not be null", options);
        assertEquals("Integer type should be set to BigInteger",
                     BigInteger.class,
                     options.getIntegerType());
    }
}
