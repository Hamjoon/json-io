package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.LinkedHashMap;

public class ReadOptionsBuilder_unknownTypeClass_30_SBDTest {

    @Test
    public void testUnknownTypeClass() {
        // JSON that references a class that does not exist.
        String json = "{\"@type\":\"com.nonexistent.Foo\",\"value\":123}";

        // Build ReadOptions that specify LinkedHashMap as the fallback for unknown types.
        ReadOptions options = new ReadOptionsBuilder()
                .unknownTypeClass(LinkedHashMap.class)
                .build();

        // Deserialize using the options.
        Object result = JsonIo.fromJson(json, options);

        // Verify that the result is an instance of the fallback class.
        assertTrue("Result should be an instance of LinkedHashMap", result instanceof LinkedHashMap);

        // Verify the contents of the map reflect the original JSON.
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) result;
        assertEquals("com.nonexistent.Foo", map.get("@type"));
        // JsonIo parses numbers as Long by default.
        assertEquals(123L, map.get("value"));
    }
}
