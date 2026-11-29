package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBigInteger_27_SBDTest {

    @Test
    public void testIntegerTypeBigInteger() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to use BigInteger for integer values and build the options
        ReadOptions options = builder.integerTypeBigInteger().build();

        // Assert: the integerType field should be set to BOTH (i.e., long or BigInteger)
        assertEquals("integerType should be set to BOTH after calling integerTypeBigInteger()",
                     ReadOptions.Integers.BOTH,
                     options.getIntegerType());
    }
}
