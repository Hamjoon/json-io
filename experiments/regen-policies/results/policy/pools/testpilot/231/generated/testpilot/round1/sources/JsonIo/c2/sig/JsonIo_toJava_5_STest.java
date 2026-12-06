package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class JsonIo_toJava_5_STest {

    @Test
    public void testToJava() {
        // Build a simple POJO represented as a Map with nested collection
        Map<String, Object> original = new HashMap<>();
        original.put("name", "Alice");
        original.put("age", 30);
        original.put("numbers", Arrays.asList(1, 2, 3));

        // Serialize the Map to a JSON string
        String json = JsonIo.toJson(original);

        // Parse the JSON string into a JsonObject (the intermediate representation)
        JsonObject jsonObject = JsonIo.toJsonObject(json);

        // Create default read options
        ReadOptions readOptions = new ReadOptionsBuilder().build();

        // Convert the JsonObject back to a Java object
        Object result = JsonIo.toJava(jsonObject, readOptions);

        // Verify the result is a Map and contains the same data as the original
        assertTrue("Result should be a Map", result instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> resultMap = (Map<String, Object>) result;

        assertEquals("Name field should match", original.get("name"), resultMap.get("name"));
        assertEquals("Age field should match", original.get("age"), resultMap.get("age"));
        assertEquals("Numbers list should match", original.get("numbers"), resultMap.get("numbers"));
    }
}
