package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import java.math.BigInteger;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBigInteger_26_SDTest {

    @Test
    public void testIntegerTypeBigInteger() {
        // JSON containing an integer that is larger than a 64‑bit long to make the type obvious
        String json = "{\"value\":12345678901234567890}";

        // Build ReadOptions that force integer values to be deserialized as BigInteger
        ReadOptions options = new ReadOptionsBuilder()
                .integerTypeBigInteger()
                .build();

        // JsonReader does not have a static jsonToJava(String, ReadOptions) method in this version.
        // Instead, create a JsonReader instance with the options and read the JSON.
        JsonReader reader = new JsonReader(options);
        Object result = reader.read(json);

        // The result should be a Map (the default root type for JSON objects)
        assertTrue("Root object should be a Map", result instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) result;

        // The value associated with the key "value" must be a BigInteger
        Object value = map.get("value");
        assertTrue("Integer value should be a BigInteger", value instanceof BigInteger);

        // Verify the actual numeric value is correct
        BigInteger expected = new BigInteger("12345678901234567890");
        assertEquals("BigInteger value does not match expected", expected, value);
    }
}
