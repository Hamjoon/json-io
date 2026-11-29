package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJava_5_STest {

    @Test
    public void testToJava() {
        // Build a JsonObject manually – JsonObject extends LinkedHashMap, so we can use put().
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("name", "Alice");
        jsonObject.put("age", 30);

        // Serialize the JsonObject to a JSON string first – JsonIo expects a JSON string (or byte[]/Reader) as input.
        String json = JsonIo.toJson(jsonObject);

        // Convert the JSON string back to a Java object using the default read options (null = defaults).
        Object result = JsonIo.toJava(json, (ReadOptions) null);

        // The default conversion should produce a Map.
        assertTrue("Result should be a Map", result instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) result;

        // Verify the map contains the expected entries.
        assertEquals("Alice", map.get("name"));
        // Json-io represents numbers as Long by default.
        assertEquals(30L, map.get("age"));
    }
}
