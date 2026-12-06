package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeLong_25_STest {

    @Test
    public void testIntegerTypeLong() {
        // JSON containing a simple integer value
        String json = "{\"value\":123}";

        // Parse with default options (no integerTypeLong)
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        @SuppressWarnings("unchecked")
        Map<String, Object> defaultResult = (Map<String, Object>) new JsonReader(json, defaultOptions).readObject();
        Object defaultValue = defaultResult.get("value");

        // Verify the default parsing yields an Integer
        assertTrue("Default parsing should produce Integer", defaultValue instanceof Integer);
        assertEquals(123, ((Integer) defaultValue).intValue());

        // Parse with integerTypeLong enabled
        ReadOptions longOptions = new ReadOptionsBuilder()
                .integerTypeLong()   // the method under test
                .build();
        @SuppressWarnings("unchecked")
        Map<String, Object> longResult = (Map<String, Object>) new JsonReader(json, longOptions).readObject();
        Object longValue = longResult.get("value");

        // Verify that the value is now a Long
        assertTrue("With integerTypeLong, parsing should produce Long", longValue instanceof Long);
        assertEquals(123L, ((Long) longValue).longValue());
    }
}
