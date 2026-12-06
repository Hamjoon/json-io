package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBigDecimal_24_SDTest {

    @Test
    public void testFloatPointBigDecimal() {
        String json = "{\"value\":1.23}";

        // ----- Default behaviour (no special option) -----
        Object defaultResult = JsonReader.jsonToJava(json);
        assertTrue("Result should be a Map", defaultResult instanceof Map);
        Map<?, ?> defaultMap = (Map<?, ?>) defaultResult;
        Object defaultValue = defaultMap.get("value");
        assertTrue("Default parsing should produce a Double", defaultValue instanceof Double);
        assertEquals(1.23, ((Double) defaultValue).doubleValue(), 0.000001);

        // ----- With floatPointBigDecimal() option enabled -----
        ReadOptions options = new ReadOptionsBuilder()
                .floatPointBigDecimal()
                .build();

        Object bigDecimalResult = JsonReader.jsonToJava(json, options);
        assertTrue("Result should be a Map", bigDecimalResult instanceof Map);
        Map<?, ?> bigDecimalMap = (Map<?, ?>) bigDecimalResult;
        Object bigDecimalValue = bigDecimalMap.get("value");
        assertTrue("With floatPointBigDecimal the value should be a BigDecimal", bigDecimalValue instanceof BigDecimal);
        assertEquals(new BigDecimal("1.23"), bigDecimalValue);
    }
}
