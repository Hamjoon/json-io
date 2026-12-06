package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link JsonObject#size()}.
 */
public class JsonObject_size_11_SBTest {

    @Test
    public void testSize() throws Exception {
        // Create a fresh JsonObject instance (default constructor is present in the library)
        JsonObject jsonObject = new JsonObject();

        // -------------------------------------------------
        // 1) items != null  → size() should return the array length
        // -------------------------------------------------
        // Prepare a simple String[] array with three elements
        String[] array = (String[]) Array.newInstance(String.class, 3);
        array[0] = "one";
        array[1] = "two";
        array[2] = "three";

        // Inject the array into the private 'items' field
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        itemsField.set(jsonObject, array);

        // Ensure jsonStore is null so the first branch is exercised
        Field jsonStoreField = JsonObject.class.getDeclaredField("jsonStore");
        jsonStoreField.setAccessible(true);
        jsonStoreField.set(jsonObject, null);

        // Verify that size() reports the array length (3)
        assertEquals("Size should reflect the length of the items array", 3, jsonObject.size());

        // -------------------------------------------------
        // 2) items == null  → size() should return jsonStore.size()
        // -------------------------------------------------
        // Clear the items field
        itemsField.set(jsonObject, null);

        // Prepare a map with two entries
        Map<String, Object> map = new HashMap<>();
        map.put("a", 1);
        map.put("b", 2);

        // Inject the map into the private 'jsonStore' field
        jsonStoreField.set(jsonObject, map);

        // Verify that size() now reflects the map size (2)
        assertEquals("Size should reflect the number of entries in jsonStore", 2, jsonObject.size());
    }
}
