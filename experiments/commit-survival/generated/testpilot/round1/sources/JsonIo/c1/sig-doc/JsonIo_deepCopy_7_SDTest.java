package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link JsonIo#deepCopy(Object, ReadOptions, WriteOptions)}.
 */
public class JsonIo_deepCopy_7_SDTest {

    @Test
    public void testDeepCopy() {
        // Build a nested map structure
        Map<String, Object> inner = new HashMap<>();
        inner.put("innerKey", "innerValue");

        Map<String, Object> original = new HashMap<>();
        original.put("number", 42);
        original.put("text", "hello");
        original.put("innerMap", inner);

        // Perform deep copy with default options (null)
        @SuppressWarnings("unchecked")
        Map<String, Object> copy = JsonIo.deepCopy(original, null, null);

        // Verify that the top‑level map is a different instance but equal content
        assertNotSame("The copy should be a different instance", original, copy);
        assertEquals("The copy should contain the same entries as the original", original, copy);

        // Verify that the nested map is also a different instance
        Object originalInner = original.get("innerMap");
        Object copyInner = copy.get("innerMap");
        assertTrue("Inner object should be a Map", originalInner instanceof Map && copyInner instanceof Map);
        assertNotSame("Nested map should be a different instance", originalInner, copyInner);
        assertEquals("Nested map content should be equal", originalInner, copyInner);

        // Mutate the copy and ensure the original is unchanged (proving deep copy)
        ((Map<String, Object>) copyInner).put("newKey", "newValue");
        assertFalse("Original inner map should not contain the new entry", ((Map<String, Object>) originalInner).containsKey("newKey"));
        assertTrue("Copy inner map should contain the new entry", ((Map<String, Object>) copyInner).containsKey("newKey"));
    }
}
