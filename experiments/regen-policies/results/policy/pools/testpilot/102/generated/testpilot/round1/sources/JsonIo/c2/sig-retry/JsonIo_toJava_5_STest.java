package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link JsonIo#toJava(JsonObject, ReadOptions)}.
 */
public class JsonIo_toJava_5_STest {

    @Test
    public void testToJava() {
        // Build a JsonObject that represents a java.util.HashMap with two entries.
        JsonObject json = new JsonObject();
        json.put("@type", "java.util.HashMap");
        json.put("key1", "value1");
        json.put("key2", 42);

        // Convert the JsonObject back to a Java object using the default ReadOptions.
        ReadOptions options = new ReadOptionsBuilder().build();
        Object result = JsonIo.toJava(json, options);

        // Verify that the result is a Map with the expected contents.
        assertTrue("Result should be a Map", result instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) result;
        assertEquals("Map should contain exactly 2 entries", 2, map.size());
        assertEquals("Value for key1 should match", "value1", map.get("key1"));
        assertEquals("Value for key2 should match", 42, map.get("key2"));
    }
}
