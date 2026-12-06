package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;

public class JsonObject_get_22_SBTest {

    @Test
    public void testGet() throws Exception {
        JsonObject jo = new JsonObject();

        // Access the private fields that back JsonObject#get(...)
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        Field jsonStoreField = JsonObject.class.getDeclaredField("jsonStore");
        jsonStoreField.setAccessible(true);

        // -----------------------------------------------------------------
        // Scenario 1: keys/items arrays are present – matching key returns value
        // -----------------------------------------------------------------
        Object[] keys = new Object[] { "a", "b" };
        Object[] items = new Object[] { Integer.valueOf(10), "hello" };
        keysField.set(jo, keys);
        itemsField.set(jo, items);
        // jsonStore is irrelevant for this path, but initialise it to avoid NPE
        jsonStoreField.set(jo, new HashMap<>());

        assertEquals(Integer.valueOf(10), jo.get("a"));
        assertEquals("hello", jo.get("b"));
        // key not present in the arrays → null
        assertNull(jo.get("c"));

        // -----------------------------------------------------------------
        // Scenario 2: keys/items are null – delegate to jsonStore
        // -----------------------------------------------------------------
        keysField.set(jo, null);
        itemsField.set(jo, null);
        Map<Object, Object> store = new HashMap<>();
        store.put("x", "value");
        jsonStoreField.set(jo, store);

        assertEquals("value", jo.get("x"));
        // key not present in jsonStore → null
        assertNull(jo.get("y"));
    }
}
