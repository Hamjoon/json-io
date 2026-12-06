package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeLong_26_STest {

    @Test
    public void testIntegerTypeLong() {
        // JSON containing a numeric value that fits in an int
        String json = "{\"value\":123}";

        // 1) Default behavior – integer values are read as Integer
        ReadOptions defaultOptions = ReadOptionsBuilder.builder().build();
        Object defaultResult = JsonReader.read(json, defaultOptions);
        assertTrue("Result should be a Map", defaultResult instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> defaultMap = (Map<String, Object>) defaultResult;
        Object defaultValue = defaultMap.get("value");
        assertNotNull("Value should not be null", defaultValue);
        assertTrue("Default integer type should be Integer", defaultValue instanceof Integer);
        assertEquals(123, ((Integer) defaultValue).intValue());

        // 2) With integerTypeLong() – integer values are forced to be Long
        ReadOptions longOptions = ReadOptionsBuilder.builder()
                                                    .integerTypeLong()
                                                    .build();
        Object longResult = JsonReader.read(json, longOptions);
        assertTrue("Result should be a Map", longResult instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> longMap = (Map<String, Object>) longResult;
        Object longValue = longMap.get("value");
        assertNotNull("Value should not be null", longValue);
        assertTrue("With integerTypeLong() the value should be a Long", longValue instanceof Long);
        assertEquals(123L, ((Long) longValue).longValue());
    }
}
