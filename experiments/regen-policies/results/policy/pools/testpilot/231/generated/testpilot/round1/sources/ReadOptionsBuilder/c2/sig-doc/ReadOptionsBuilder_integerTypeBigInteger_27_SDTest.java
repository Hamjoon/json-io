package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBigInteger_27_SDTest {

    @Test
    public void testIntegerTypeBigInteger() {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to use BigInteger for integer values and build the options
        ReadOptions options = builder.integerTypeBigInteger().build();

        // Assert: the integer type configured in the resulting ReadOptions must be java.math.BigInteger
        assertNotNull("ReadOptions should not be null", options);
        assertEquals("Integer type should be BigInteger",
                java.math.BigInteger.class,
                options.getIntegerType());
    }
}
