package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

public class JsonObject_size_11_SBTest {

    @Test
    public void testSize() throws Exception {
        // Create a fresh JsonObject instance
        JsonObject jsonObject = new JsonObject();

        // -------------------------------------------------
        // Scenario 1: items array is non‑null – size() should
        // return the length of the array.
        // -------------------------------------------------
        // Prepare a sample array with three elements
        Object[] sampleArray = new Object[] { "a", "b", "c" };

        // Use reflection to inject the array into the private 'items' field
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        itemsField.set(jsonObject, sampleArray);

        // Verify that size() reports the array length (3)
        assertEquals("When 'items' is set, size() should return its length.", 3, jsonObject.size());

        // -------------------------------------------------
        // Scenario 2: items is null – size() should delegate to jsonStore
        // -------------------------------------------------
        // Null out the items field
        itemsField.set(jsonObject, null);

        // Prepare a map with a known number of entries
        Map<String, Object> sampleMap = new HashMap<>();
        sampleMap.put("one", 1);
        sampleMap.put("two", 2);
        sampleMap.put("three", 3);
        sampleMap.put("four", 4);

        // Inject the map into the private 'jsonStore' field
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        storeField.set(jsonObject, sampleMap);

        // Verify that size() now reflects the map size (4)
        assertEquals("When 'items' is null, size() should return jsonStore.size().", 4, jsonObject.size());
    }
}
