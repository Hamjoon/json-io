package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import java.util.Map;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsNativeJsonObjects_20_SDTest {

    @Test
    public void testReturnAsNativeJsonObjects() {
        // JSON that contains a primitive, an array and a boolean value
        String json = "{\"num\":123,\"arr\":[true,false]}";

        // Build ReadOptions with the native‑json‑objects flag turned on
        ReadOptions options = new ReadOptionsBuilder()
                                    .returnAsNativeJsonObjects()
                                    .build();

        // Parse the JSON using the options
        Object result = JsonReader.read(json, options);

        // The top‑level object must be a java.util.Map (native JSON object)
        assertTrue("Result should be a Map when returnAsNativeJsonObjects is enabled", result instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) result;

        // Verify the numeric value is returned as a Long (native JSON number)
        assertTrue("Numeric value should be a Long", map.get("num") instanceof Long);
        assertEquals(123L, map.get("num"));

        // Verify the array is returned as a java.util.List (native JSON array)
        assertTrue("Array value should be a List", map.get("arr") instanceof List);
        @SuppressWarnings("unchecked")
        List<Object> list = (List<Object>) map.get("arr");

        // Verify the boolean values are native Booleans
        assertEquals(Boolean.TRUE, list.get(0));
        assertEquals(Boolean.FALSE, list.get(1));
    }
}
