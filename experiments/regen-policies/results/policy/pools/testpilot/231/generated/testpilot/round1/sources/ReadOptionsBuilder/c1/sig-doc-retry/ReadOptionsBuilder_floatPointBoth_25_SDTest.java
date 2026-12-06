package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBoth_25_SDTest {

    @Test
    public void testFloatPointBoth() {
        // Build ReadOptions with floatPointBoth enabled
        ReadOptions options = new ReadOptionsBuilder()
                .floatPointBoth()
                .build();

        // 1) A normal floating‑point value that fits in a Double
        String jsonDouble = "{\"a\":1.23}";
        JsonReader readerDouble = new JsonReader(jsonDouble, options);
        Object resultDouble = readerDouble.readObject();
        assertTrue("Result should be a Map", resultDouble instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> mapDouble = (Map<String, Object>) resultDouble;
        Object aValue = mapDouble.get("a");
        assertNotNull("Key 'a' should be present", aValue);
        assertTrue("Value for 'a' should be a Double when precision fits", aValue instanceof Double);
        assertEquals(1.23, ((Double) aValue).doubleValue(), 0.000001);

        // 2) A high‑precision floating‑point value that cannot be represented exactly as a Double
        String jsonBigDecimal = "{\"b\":0.12345678901234567890123456789}";
        JsonReader readerBigDecimal = new JsonReader(jsonBigDecimal, options);
        Object resultBigDecimal = readerBigDecimal.readObject();
        assertTrue("Result should be a Map", resultBigDecimal instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> mapBigDecimal = (Map<String, Object>) resultBigDecimal;
        Object bValue = mapBigDecimal.get("b");
        assertNotNull("Key 'b' should be present", bValue);
        assertTrue("Value for 'b' should be a BigDecimal when precision exceeds Double", bValue instanceof BigDecimal);
        // Verify that the BigDecimal retains the original string representation (scale & precision)
        assertEquals(new BigDecimal("0.12345678901234567890123456789"), bValue);
    }
}
