package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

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
        assertEquals("Integer type should be set to BigInteger",
                java.math.BigInteger.class,
                options.getIntegerType());
    }
}
