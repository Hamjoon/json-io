package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;

public class JsonObject_equals_16_SBTest {

    @Test
    public void testEquals() throws Exception {
        // base object
        JsonObject obj1 = new JsonObject();
        setFields(obj1, new Object[]{1, "a"}, new String[]{"k1", "k2"}, mapOf("x", 10));

        // identical object (different instance)
        JsonObject obj2 = new JsonObject();
        setFields(obj2, new Object[]{1, "a"}, new String[]{"k1", "k2"}, mapOf("x", 10));

        // same reference
        assertTrue(obj1.equals(obj1));

        // symmetry & equality
        assertTrue(obj1.equals(obj2));
        assertTrue(obj2.equals(obj1));

        // different type
        assertFalse(obj1.equals("some string"));

        // different items array
        JsonObject diffItems = new JsonObject();
        setFields(diffItems, new Object[]{2, "a"}, new String[]{"k1", "k2"}, mapOf("x", 10));
        assertFalse(obj1.equals(diffItems));

        // different keys array
        JsonObject diffKeys = new JsonObject();
        setFields(diffKeys, new Object[]{1, "a"}, new String[]{"k1", "k3"}, mapOf("x", 10));
        assertFalse(obj1.equals(diffKeys));

        // different jsonStore map
        JsonObject diffStore = new JsonObject();
        setFields(diffStore, new Object[]{1, "a"}, new String[]{"k1", "k2"}, mapOf("x", 20));
        assertFalse(obj1.equals(diffStore));

        // both objects have null items and keys but same map
        JsonObject nullBoth1 = new JsonObject();
        setFields(nullBoth1, null, null, mapOf("x", 10));
        JsonObject nullBoth2 = new JsonObject();
        setFields(nullBoth2, null, null, mapOf("x", 10));
        assertTrue(nullBoth1.equals(nullBoth2));

        // one object has null items while the other does not
        JsonObject nullItems = new JsonObject();
        setFields(nullItems, null, new String[]{"k1", "k2"}, mapOf("x", 10));
        assertFalse(obj1.equals(nullItems));
    }

    /** Helper to create a simple map with a single entry. */
    private static Map<String, Object> mapOf(String key, Object value) {
        Map<String, Object> map = new HashMap<>();
        map.put(key, value);
        return map;
    }

    /** Uses reflection to set the private fields of JsonObject. */
    private static void setFields(JsonObject target, Object[] items, String[] keys, Map<String, Object> jsonStore) throws Exception {
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        itemsField.set(target, items);

        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        keysField.set(target, keys);

        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        storeField.set(target, jsonStore);
    }
}
