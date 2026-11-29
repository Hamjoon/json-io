package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBigDecimal_24_STest {

    @Test
    public void testFloatPointBigDecimal() {
        // Build ReadOptions that force floating‑point numbers to be read as BigDecimal
        ReadOptions options = new ReadOptionsBuilder()
                .floatPointBigDecimal()
                .build();

        // JSON containing a floating‑point value
        String json = "{\"value\":1.23}";

        // Read the JSON into a generic Map using the custom options
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) JsonReader.read(json, options);

        // Verify the map contains the key
        assertTrue("Result map should contain key 'value'", result.containsKey("value"));

        // Verify the value is a BigDecimal and has the expected numeric value
        Object value = result.get("value");
        assertTrue("Value should be a BigDecimal when floatPointBigDecimal() is enabled", value instanceof BigDecimal);
        assertEquals("BigDecimal value should match the JSON number", new BigDecimal("1.23"), value);
    }
}
