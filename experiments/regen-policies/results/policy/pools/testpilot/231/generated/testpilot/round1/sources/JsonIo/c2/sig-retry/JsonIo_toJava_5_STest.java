package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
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

        // Serialize the Map to a JSON string using default write options
        WriteOptions writeOptions = new WriteOptionsBuilder().build();
        String json = JsonIo.toJson(original, writeOptions);

        // Create default read options
        ReadOptions readOptions = new ReadOptionsBuilder().build();

        // Convert the JSON string back to a Java object
        Object result = JsonIo.toJava(json, readOptions);

        // Verify the result is a Map and contains the same data as the original
        assertTrue("Result should be a Map", result instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> resultMap = (Map<String, Object>) result;

        assertEquals("Name field should match", original.get("name"), resultMap.get("name"));
        assertEquals("Age field should match", original.get("age"), resultMap.get("age"));

        // Numbers list may be deserialized as List<Long> – compare element‑wise as strings
        @SuppressWarnings("unchecked")
        List<Object> originalNumbers = (List<Object>) original.get("numbers");
        @SuppressWarnings("unchecked")
        List<Object> resultNumbers = (List<Object>) resultMap.get("numbers");
        assertEquals("Numbers list size should match", originalNumbers.size(), resultNumbers.size());
        for (int i = 0; i < originalNumbers.size(); i++) {
            assertEquals("Number at index " + i + " should match",
                    originalNumbers.get(i).toString(),
                    resultNumbers.get(i).toString());
        }
    }
}
