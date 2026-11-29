package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonIo;
import java.math.BigInteger;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBigInteger_27_STest {

    @Test
    public void testIntegerTypeBigInteger() {
        // JSON containing a simple integer value
        String json = "{\"num\":123}";

        // Build default options (no integer type customization)
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();

        // Read the JSON using the default options
        @SuppressWarnings("unchecked")
        Map<String, Object> defaultResult = (Map<String, Object>) JsonIo.read(json, defaultOptions);
        Object defaultValue = defaultResult.get("num");

        // The default integer type should be Long (the library's default)
        assertTrue("Default integer type should be Long",
                defaultValue instanceof Long);

        // Build options with integerTypeBigInteger() enabled
        ReadOptions bigIntOptions = new ReadOptionsBuilder()
                .integerTypeBigInteger()
                .build();

        // Read the same JSON using the BigInteger‑configured options
        @SuppressWarnings("unchecked")
        Map<String, Object> bigIntResult = (Map<String, Object>) JsonIo.read(json, bigIntOptions);
        Object bigIntValue = bigIntResult.get("num");

        // Verify that the integer type is now BigInteger
        assertTrue("integerTypeBigInteger() should cause integers to be deserialized as BigInteger",
                bigIntValue instanceof BigInteger);
    }
}
