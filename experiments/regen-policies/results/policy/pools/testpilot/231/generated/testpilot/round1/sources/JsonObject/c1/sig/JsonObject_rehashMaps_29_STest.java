package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonObject_rehashMaps_29_STest {

    @Test
    public void testRehashMaps() throws Exception {
        // Build a JsonObject whose internal map is a LinkedHashMap containing another LinkedHashMap
        LinkedHashMap<String, Object> inner = new LinkedHashMap<>();
        inner.put("innerKey", "innerValue");

        LinkedHashMap<String, Object> outer = new LinkedHashMap<>();
        outer.put("innerMap", inner);
        outer.put("simpleKey", "simpleValue");

        JsonObject jsonObject = new JsonObject();

        // Inject the crafted map via reflection (JsonObject stores its data in a private field named "map")
        Field mapField = JsonObject.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(jsonObject, outer);

        // Verify the pre‑condition: both outer and inner maps are LinkedHashMap instances
        Object beforeOuter = mapField.get(jsonObject);
        assertTrue("Outer map should be a LinkedHashMap before rehash", beforeOuter instanceof LinkedHashMap);
        Object beforeInner = ((Map<?, ?>) beforeOuter).get("innerMap");
        assertTrue("Inner map should be a LinkedHashMap before rehash", beforeInner instanceof LinkedHashMap);

        // Call the method under test
        jsonObject.rehashMaps();

        // Verify that the outer map has been rehashed to a HashMap
        Object afterOuter = mapField.get(jsonObject);
        assertTrue("Outer map should be a HashMap after rehash", afterOuter instanceof HashMap);
        assertFalse("Outer map should no longer be a LinkedHashMap after rehash", afterOuter instanceof LinkedHashMap);

        // Verify that the inner map has also been rehashed to a HashMap
        Object afterInner = ((Map<?, ?>) afterOuter).get("innerMap");
        assertTrue("Inner map should be a HashMap after rehash", afterInner instanceof HashMap);
        assertFalse("Inner map should no longer be a LinkedHashMap after rehash", afterInner instanceof LinkedHashMap);
    }
}
