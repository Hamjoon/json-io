package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.math.BigInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBigInteger_26_SDTest {

    @Test
    public void testIntegerTypeBigInteger() {
        // Build a ReadOptions instance with integer type set to BigInteger
        ReadOptions options = new ReadOptionsBuilder()
                .integerTypeBigInteger()
                .build();

        // Verify that the integer type is indeed BigInteger.class
        assertEquals("Integer type should be BigInteger when integerTypeBigInteger() is used",
                BigInteger.class, options.getIntegerClass());
    }
}
