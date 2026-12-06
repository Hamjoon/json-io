package com.cedarsoftware.io;

import com.cedarsoftware.util.io.ReadOptionsBuilder;
import com.cedarsoftware.util.io.JsonReader;
import java.util.Map;
import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBigDecimal_24_STest {

    @Test
    public void testFloatPointBigDecimal() {
        // JSON containing a simple floating‑point number
        String json = "{\"value\":1.23}";

        // 1️⃣ Default behaviour – without any ReadOptions the value is a Double
        Object defaultResult = JsonReader.read(json);
        assertTrue("Result should be a Map", defaultResult instanceof Map);
        Map<?, ?> defaultMap = (Map<?, ?>) defaultResult;
        Object defaultValue = defaultMap.get("value");
        assertTrue("Default value should be a Double", defaultValue instanceof Double);
        assertEquals(1.23, ((Double) defaultValue).doubleValue(), 0.000001);

        // 2️⃣ With floatPointBigDecimal() – the value must be a BigDecimal
        ReadOptionsBuilder builder = new ReadOptionsBuilder().floatPointBigDecimal();
        Object bigDecimalResult = JsonReader.read(json, builder.build());
        assertTrue("Result should be a Map", bigDecimalResult instanceof Map);
        Map<?, ?> bigDecimalMap = (Map<?, ?>) bigDecimalResult;
        Object bigDecimalValue = bigDecimalMap.get("value");
        assertTrue("With floatPointBigDecimal, value should be a BigDecimal", bigDecimalValue instanceof BigDecimal);
        assertEquals(new BigDecimal("1.23"), bigDecimalValue);
    }
}
