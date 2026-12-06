package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBigDecimal_24_SDTest {

    @Test
    public void testFloatPointBigDecimal() {
        // JSON containing a floating‑point number
        String json = "{\"value\":1.23}";

        // Build ReadOptions that request floating‑point numbers be returned as BigDecimal
        ReadOptions options = new ReadOptionsBuilder()
                                   .floatPointBigDecimal()
                                   .build();

        // Deserialize using the options
        Object result = JsonReader.jsonToJava(json, options);

        // Verify the result is a Map and the value is a BigDecimal with the expected value
        assertTrue("Result should be a Map", result instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) result;
        Object value = map.get("value");
        assertNotNull("Map should contain key 'value'", value);
        assertTrue("Value should be a BigDecimal", value instanceof BigDecimal);
        assertEquals("BigDecimal value should match the JSON number",
                     new BigDecimal("1.23"), value);
    }
}
