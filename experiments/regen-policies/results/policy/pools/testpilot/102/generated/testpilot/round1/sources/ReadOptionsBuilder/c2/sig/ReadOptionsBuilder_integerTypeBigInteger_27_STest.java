package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.math.BigInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBigInteger_27_STest {

    @Test
    public void testIntegerTypeBigInteger() {
        // Build default options (no integer type customization)
        ReadOptionsBuilder defaultBuilder = new ReadOptionsBuilder();
        ReadOptions defaultOptions = defaultBuilder.build();

        // The default integer type should NOT be BigInteger (it is usually Long)
        assertNotEquals("Default integer type should not be BigInteger",
                BigInteger.class, defaultOptions.getIntegerType());

        // Build options with integerTypeBigInteger() enabled
        ReadOptionsBuilder bigIntBuilder = new ReadOptionsBuilder();
        ReadOptions bigIntOptions = bigIntBuilder.integerTypeBigInteger().build();

        // Verify that the integer type is now BigInteger
        assertEquals("integerTypeBigInteger() should set integer type to BigInteger",
                BigInteger.class, bigIntOptions.getIntegerType());
    }
}
