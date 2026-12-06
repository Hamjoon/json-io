package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJava_5_SBTest {

    @Test
    public void testToJava() {
        // Arrange: create a simple POJO represented as a Map and serialize it to a JsonObject
        Map<String, Object> original = new HashMap<>();
        original.put("name", "Bob");
        original.put("age", 42);

        // Use the default options (no explicit WriteOptions needed)
        JsonObject json = JsonIo.toJson(original);

        // Act: convert the JsonObject back to a Java object using the default ReadOptions
        Object result = JsonIo.toJava(json);

        // Assert: the result should be a Map with the same contents as the original
        assertTrue("Result should be a Map", result instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> resultMap = (Map<String, Object>) result;

        assertEquals("Bob", resultMap.get("name"));
        assertEquals(42, resultMap.get("age"));
        assertEquals(original.size(), resultMap.size());
    }
}
