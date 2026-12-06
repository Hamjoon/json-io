package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import java.math.BigInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBigInteger_27_STest {

    @Test
    public void testIntegerTypeBigInteger() {
        // JSON number that exceeds the range of a Long to guarantee the type matters
        String json = "123456789012345678901234567890";

        // Build the ReadOptions with integerTypeBigInteger() enabled
        ReadOptions options = new ReadOptionsBuilder()
                .integerTypeBigInteger()
                .build();

        // Deserialize the JSON number using a JsonReader instance that accepts ReadOptions
        JsonReader reader = new JsonReader(options);
        Object result = reader.read(json);

        // Verify that the result is a BigInteger and has the correct value
        assertTrue("Result should be a BigInteger", result instanceof BigInteger);
        BigInteger expected = new BigInteger(json);
        assertEquals("BigInteger value should match the JSON number", expected, result);
    }
}
