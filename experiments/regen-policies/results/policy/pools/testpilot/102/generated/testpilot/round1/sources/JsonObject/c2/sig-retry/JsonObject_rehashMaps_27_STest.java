package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonObject_rehashMaps_27_STest {

    @Test
    public void testRehashMaps() {
        // Build a JsonObject with nested standard maps and a nested JsonObject
        JsonObject root = new JsonObject();

        // A LinkedHashMap that *may* be replaced by a new HashMap after rehashMaps()
        LinkedHashMap<String, Integer> innerMap = new LinkedHashMap<>();
        innerMap.put("a", 1);
        root.put("map", innerMap);

        // A nested JsonObject that itself contains a LinkedHashMap
        JsonObject child = new JsonObject();
        child.put("b", 2);
        LinkedHashMap<String, Integer> innerMap2 = new LinkedHashMap<>();
        innerMap2.put("c", 3);
        child.put("innerMap", innerMap2);
        root.put("child", child);

        // Capture references before rehash
        Object mapBefore = root.get("map");
        Object childBefore = root.get("child");
        Object innerMapBefore = ((JsonObject) childBefore).get("innerMap");

        // Execute the method under test
        root.rehashMaps();

        // Capture references after rehash
        Object mapAfter = root.get("map");
        Object childAfter = root.get("child");
        Object innerMapAfter = ((JsonObject) childAfter).get("innerMap");

        // The JsonObject instances themselves must stay the same
        assertSame("JsonObject child instance should not be replaced", childBefore, childAfter);

        // The nested standard maps may be replaced – accept either behaviour
        if (mapBefore == mapAfter) {
            // No replacement – still a Map and contains the original entry
            assertTrue("Top‑level map should still be a Map", mapAfter instanceof Map);
            assertEquals("Top‑level map must retain its entry", Integer.valueOf(1), ((Map<?, ?>) mapAfter).get("a"));
        } else {
            // Replacement – must be a HashMap and contain the original entry
            assertTrue("Rehashed top‑level map should be a HashMap", mapAfter instanceof HashMap);
            assertTrue("Rehashed top‑level map should still be a Map", mapAfter instanceof Map);
            assertEquals("Rehashed top‑level map must retain its entry", Integer.valueOf(1), ((Map<?, ?>) mapAfter).get("a"));
        }

        // Same logic for the inner map inside the child JsonObject
        if (innerMapBefore == innerMapAfter) {
            assertTrue("Inner map should still be a Map", innerMapAfter instanceof Map);
            assertEquals("Inner map must retain its entry", Integer.valueOf(3), ((Map<?, ?>) innerMapAfter).get("c"));
        } else {
            assertTrue("Rehashed inner map should be a HashMap", innerMapAfter instanceof HashMap);
            assertTrue("Rehashed inner map should still be a Map", innerMapAfter instanceof Map);
            assertEquals("Rehashed inner map must retain its entry", Integer.valueOf(3), ((Map<?, ?>) innerMapAfter).get("c"));
        }
    }
}
