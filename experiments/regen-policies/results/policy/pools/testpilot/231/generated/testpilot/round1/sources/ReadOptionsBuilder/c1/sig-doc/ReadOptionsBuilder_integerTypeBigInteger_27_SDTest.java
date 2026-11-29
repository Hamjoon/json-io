package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.math.BigInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBigInteger_27_SDTest {

    @Test
    public void testIntegerTypeBigInteger() {
        // Build default options and verify the integer type is NOT BigInteger
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertNotEquals("Default integer type should not be BigInteger",
                BigInteger.class, defaultOptions.getIntegerType());

        // Build options with integerTypeBigInteger() and verify the integer type IS BigInteger
        ReadOptions bigIntOptions = new ReadOptionsBuilder()
                .integerTypeBigInteger()
                .build();

        assertEquals("integerTypeBigInteger() should configure the integer type to BigInteger",
                BigInteger.class, bigIntOptions.getIntegerType());
    }
}
