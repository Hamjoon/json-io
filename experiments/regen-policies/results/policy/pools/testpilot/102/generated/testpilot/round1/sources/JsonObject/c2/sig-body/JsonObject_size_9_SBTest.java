package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

public class JsonObject_size_9_SBTest {

    @Test
    public void testSize() throws Exception {
        // ----- case 1: items array is non‑null -----
        JsonObject jsonWithArray = new JsonObject();

        // set the private 'items' field to an array of length 3
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        Object[] array = new Object[] { "one", "two", "three" };
        itemsField.set(jsonWithArray, array);

        // ensure the jsonStore is null so size() uses the array length
        Field jsonStoreField = JsonObject.class.getDeclaredField("jsonStore");
        jsonStoreField.setAccessible(true);
        jsonStoreField.set(jsonWithArray, null);

        assertEquals("Size should reflect array length when items is set", 3, jsonWithArray.size());

        // ----- case 2: items is null, jsonStore map is non‑null -----
        JsonObject jsonWithMap = new JsonObject();

        // clear the items field
        itemsField.set(jsonWithMap, null);

        // populate jsonStore with two entries
        Map<String, Object> map = new HashMap<>();
        map.put("first", 1);
        map.put("second", 2);
        jsonStoreField.set(jsonWithMap, map);

        assertEquals("Size should reflect map size when items is null", 2, jsonWithMap.size());
    }
}
