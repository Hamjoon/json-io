package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link JsonObject#size()}.
 */
public class JsonObject_size_9_SBTest {

    @Test
    public void testSize() throws Exception {
        // Create a fresh JsonObject instance using the public no‑arg constructor.
        JsonObject jsonObject = new JsonObject();

        // --------------------------------------------------------------------
        // Scenario 1: items array is non‑null – size() should return the array length.
        // --------------------------------------------------------------------
        Object[] array = new Object[] { "one", "two", "three", "four" };
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        itemsField.set(jsonObject, array);

        // Ensure jsonStore is null so that the array path is taken.
        Field jsonStoreField = JsonObject.class.getDeclaredField("jsonStore");
        jsonStoreField.setAccessible(true);
        jsonStoreField.set(jsonObject, null);

        assertEquals("When items array is set, size() must return its length",
                array.length, jsonObject.size());

        // --------------------------------------------------------------------
        // Scenario 2: items is null and jsonStore map is populated – size() should
        // return the map's size.
        // --------------------------------------------------------------------
        itemsField.set(jsonObject, null); // clear the array

        Map<String, Object> map = new HashMap<>();
        map.put("alpha", 1);
        map.put("beta", 2);
        jsonStoreField.set(jsonObject, map);

        assertEquals("When items is null, size() must return jsonStore size",
                map.size(), jsonObject.size());
    }
}
