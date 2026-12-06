package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBigInteger_26_SBDTest {

    @Test
    public void testIntegerTypeBigInteger() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to use BigInteger for integer values
        ReadOptions options = builder.integerTypeBigInteger().build();

        // Assert: the integer type option should be set to BIGINTEGER after calling integerTypeBigInteger()
        assertEquals("The integer type should be BIGINTEGER after calling integerTypeBigInteger()",
                ReadOptions.Integers.BIGINTEGER, options.getIntegerType());
    }
}
