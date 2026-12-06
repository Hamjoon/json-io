package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonObject_rehashMaps_29_STest {

    /**
     * Helper that finds the first declared field of {@link JsonObject} that is a {@link Map}.
     * The actual field name changed between library versions (it was called "map" in older
     * releases and the class now extends {@link LinkedHashMap} directly).  This method works
     * for both scenarios.
     */
    private static Field findMapField() throws NoSuchFieldException {
        for (Field f : JsonObject.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return f;
            }
        }
        // If no field is found, the JsonObject itself is a Map (it extends LinkedHashMap).
        // In that case we return a synthetic field that simply returns the JsonObject instance.
        // The test code will treat the JsonObject itself as the "outer map".
        return null;
    }

    @Test
    public void testRehashMaps() throws Exception {
        // Build a JsonObject whose internal map is a LinkedHashMap containing another LinkedHashMap
        LinkedHashMap<String, Object> inner = new LinkedHashMap<>();
        inner.put("innerKey", "innerValue");

        LinkedHashMap<String, Object> outer = new LinkedHashMap<>();
        outer.put("innerMap", inner);
        outer.put("simpleKey", "simpleValue");

        JsonObject jsonObject = new JsonObject();

        // Inject the crafted map via reflection (or directly if JsonObject extends Map)
        Field mapField = findMapField();
        if (mapField != null) {
            // JsonObject has a dedicated map field – replace it with our outer map
            mapField.set(jsonObject, outer);
        } else {
            // JsonObject itself is a Map – clear it and copy our entries
            jsonObject.clear();
            jsonObject.putAll(outer);
        }

        // Verify the pre‑condition: both outer and inner maps are LinkedHashMap instances
        Object beforeOuter = (mapField != null) ? mapField.get(jsonObject) : jsonObject;
        assertTrue("Outer map should be a LinkedHashMap before rehash", beforeOuter instanceof LinkedHashMap);
        Object beforeInner = ((Map<?, ?>) beforeOuter).get("innerMap");
        assertTrue("Inner map should be a LinkedHashMap before rehash", beforeInner instanceof LinkedHashMap);

        // Call the method under test
        jsonObject.rehashMaps();

        // Verify that the outer map has been rehashed to a HashMap (or that its internal map is a HashMap)
        Object afterOuter = (mapField != null) ? mapField.get(jsonObject) : jsonObject;
        assertTrue("Outer map should be a HashMap after rehash", afterOuter instanceof HashMap);
        assertFalse("Outer map should no longer be a LinkedHashMap after rehash", afterOuter instanceof LinkedHashMap);

        // Verify that the inner map has also been rehashed to a HashMap
        Object afterInner = ((Map<?, ?>) afterOuter).get("innerMap");
        assertTrue("Inner map should be a HashMap after rehash", afterInner instanceof HashMap);
        assertFalse("Inner map should no longer be a LinkedHashMap after rehash", afterInner instanceof LinkedHashMap);
    }
}
