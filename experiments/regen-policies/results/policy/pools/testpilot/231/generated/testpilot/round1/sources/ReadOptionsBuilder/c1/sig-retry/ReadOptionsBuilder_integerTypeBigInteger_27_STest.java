package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.math.BigInteger;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBigInteger_27_STest {

    @Test
    public void testIntegerTypeBigInteger() throws Exception {
        // Build a ReadOptions instance with integer type set to BigInteger
        ReadOptions options = new ReadOptionsBuilder()
                .integerTypeBigInteger()
                .build();

        // A JSON representation of a large integer that does not fit into a long
        String json = "123456789012345678901234567890";

        // Deserialize using the configured options
        Object result = JsonIo.fromJson(json, options);

        // Verify that the result is a BigInteger and has the expected value
        assertTrue("Result should be a BigInteger when integerTypeBigInteger() is used",
                result instanceof BigInteger);
        assertEquals("The deserialized BigInteger value is incorrect",
                new BigInteger(json), result);
    }
}
