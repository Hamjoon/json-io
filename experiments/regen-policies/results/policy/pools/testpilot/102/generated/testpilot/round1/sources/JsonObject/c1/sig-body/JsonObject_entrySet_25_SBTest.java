package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import java.util.*;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class JsonObject_entrySet_25_SBTest {

    @Test
    public void testEntrySet() throws Exception {
        // -------------------------------------------------
        // 1) Test the branch where keys/items arrays are set
        // -------------------------------------------------
        JsonObject obj = new JsonObject();                     // empty instance
        // inject keys and items via reflection
        Field keysField = JsonObject.class.getDeclaredField("keys");
        Field itemsField = JsonObject.class.getDeclaredField("items");
        Field jsonStoreField = JsonObject.class.getDeclaredField("jsonStore");
        keysField.setAccessible(true);
        itemsField.setAccessible(true);
        jsonStoreField.setAccessible(true);

        Object[] keys = new Object[] { "a", "b" };
        Object[] items = new Object[] { 1, 2 };
        keysField.set(obj, keys);
        itemsField.set(obj, items);
        jsonStoreField.set(obj, null);                         // force the keys/items path

        Set<Map.Entry<Object, Object>> entrySet = obj.entrySet();
        assertEquals("Entry set size should match number of keys", 2, entrySet.size());

        // collect entries into a map for easy verification
        Map<Object, Object> collected = new HashMap<>();
        for (Map.Entry<Object, Object> e : entrySet) {
            collected.put(e.getKey(), e.getValue());
        }
        assertEquals("Value for key 'a' should be 1", 1, collected.get("a"));
        assertEquals("Value for key 'b' should be 2", 2, collected.get("b"));

        // test setValue on one of the entries and verify underlying array changes
        for (Map.Entry<Object, Object> e : entrySet) {
            if ("a".equals(e.getKey())) {
                Object old = e.setValue(10);
                assertEquals("Old value returned by setValue should be 1", 1, old);
                break;
            }
        }
        // verify the items array now holds the new value
        Object[] itemsAfter = (Object[]) itemsField.get(obj);
        assertEquals("Item at index 0 should have been updated to 10", 10, itemsAfter[0]);

        // -------------------------------------------------
        // 2) Test the fallback branch that uses jsonStore.entrySet()
        // -------------------------------------------------
        Map<String, Integer> backingMap = new LinkedHashMap<>();
        backingMap.put("x", 5);
        JsonObject obj2 = new JsonObject(backingMap);          // constructor that populates jsonStore

        Set<Map.Entry<Object, Object>> entrySet2 = obj2.entrySet();
        assertEquals("Fallback entry set size should be 1", 1, entrySet2.size());

        Map.Entry<Object, Object> onlyEntry = entrySet2.iterator().next();
        assertEquals("Key should be 'x'", "x", onlyEntry.getKey());
        assertEquals("Value should be 5", 5, onlyEntry.getValue());
    }
}
