package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBigDecimal_23_SDTest {

    @Test
    public void testFloatPointBigDecimal() {
        // JSON containing a floating‑point number
        String json = "{\"value\":123.45}";

        // Parse with the default options – the number should be a Double
        Object defaultResult = JsonReader.jsonToJava(json);
        assertTrue("Default parsing should produce a Map", defaultResult instanceof Map);
        Map<?, ?> defaultMap = (Map<?, ?>) defaultResult;
        Object defaultValue = defaultMap.get("value");
        assertTrue("Default value should be a Double", defaultValue instanceof Double);
        assertEquals(123.45, ((Double) defaultValue).doubleValue(), 0.0);

        // Parse with the floatPointBigDecimal option – the number should be a BigDecimal
        ReadOptions options = new ReadOptionsBuilder()
                .floatPointBigDecimal()
                .build();

        Object bigDecimalResult = JsonReader.jsonToJava(json, options);
        assertTrue("BigDecimal parsing should produce a Map", bigDecimalResult instanceof Map);
        Map<?, ?> bigDecimalMap = (Map<?, ?>) bigDecimalResult;
        Object bigDecimalValue = bigDecimalMap.get("value");
        assertTrue("Value should be a BigDecimal when floatPointBigDecimal is enabled", bigDecimalValue instanceof BigDecimal);
        assertEquals(new BigDecimal("123.45"), bigDecimalValue);
    }
}
