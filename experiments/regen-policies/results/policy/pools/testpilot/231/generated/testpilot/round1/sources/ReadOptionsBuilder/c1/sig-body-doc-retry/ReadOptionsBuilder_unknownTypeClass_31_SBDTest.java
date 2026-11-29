package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.util.Map;
import java.util.LinkedHashMap;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_unknownTypeClass_31_SBDTest {

    @Test
    public void testUnknownTypeClass() {
        // JSON that references a class that does not exist on the classpath
        String json = "{\"@type\":\"com.nonexistent.Foo\",\"a\":1,\"b\":\"x\"}";

        // 1. Without configuring unknownTypeClass the reader must fail with JsonIoException
        ReadOptions defaultOptions = new ReadOptionsBuilder().build(); // default options (no unknownTypeClass)
        try {
            JsonIo.read(json, defaultOptions);
            fail("Expected JsonIoException when unknown type is encountered without unknownTypeClass set");
        } catch (JsonIoException ignored) {
            // expected path
        }

        // 2. Configure unknownTypeClass to LinkedHashMap and verify the JSON is read into a map
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.unknownTypeClass(LinkedHashMap.class);
        ReadOptions optionsWithMap = builder.build();

        Object result = JsonIo.read(json, optionsWithMap);

        assertTrue("Result should be a Map when unknownTypeClass is set", result instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) result;

        // Verify the map contains the expected entries from the JSON
        assertEquals("Field 'a' should be deserialized as 1", 1, ((Number) map.get("a")).intValue());
        assertEquals("Field 'b' should be deserialized as \"x\"", "x", map.get("b"));
    }
}
