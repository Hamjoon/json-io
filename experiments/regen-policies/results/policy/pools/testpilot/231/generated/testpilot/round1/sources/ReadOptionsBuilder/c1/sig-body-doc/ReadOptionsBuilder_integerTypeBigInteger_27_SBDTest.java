package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBigInteger_27_SBDTest {

    @Test
    public void testIntegerTypeBigInteger() {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to use BigInteger for integer values and build the options
        ReadOptions options = builder.integerTypeBigInteger().build();

        // Assert: the integer type should be set to BOTH (Long and BigInteger)
        assertEquals("The integer type should be BOTH when integerTypeBigInteger() is called",
                ReadOptions.Integers.BOTH, options.getIntegerType());
    }
}
