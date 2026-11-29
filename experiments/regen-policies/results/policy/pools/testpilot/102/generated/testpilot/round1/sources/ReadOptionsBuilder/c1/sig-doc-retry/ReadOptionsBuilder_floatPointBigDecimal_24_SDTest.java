package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBigDecimal_24_SDTest {

    @Test
    public void testFloatPointBigDecimal() {
        // JSON containing a floating‑point number
        String json = "{\"value\":1.23}";

        // Build ReadOptions with the floatPointBigDecimal flag enabled
        ReadOptions options = new ReadOptionsBuilder()
                .floatPointBigDecimal()
                .build();

        // Deserialize using the configured options
        Object result = JsonReader.jsonToJava(json, options);

        // Verify the top‑level object is a Map
        assertTrue("Result should be a Map", result instanceof Map);
        Map<?, ?> map = (Map<?, ?>) result;

        // Verify the value is a BigDecimal and has the expected numeric value
        Object value = map.get("value");
        assertTrue("Floating‑point value should be a BigDecimal", value instanceof BigDecimal);
        assertEquals(new BigDecimal("1.23"), value);
    }
}
