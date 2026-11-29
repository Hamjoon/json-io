package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Map.Entry;

import static org.junit.Assert.*;

public class JsonObject_asTwoArrays_28_SDTest {

    @Test
    public void testAsTwoArrays() throws Exception {
        // ------------------------------------------------------------
        // 1) Build a JsonObject with a couple of entries (String keys)
        // ------------------------------------------------------------
        JsonObject jo = new JsonObject();
        jo.put("first", 10);
        jo.put("second", "value");

        // ------------------------------------------------------------
        // 2) Call asTwoArrays() – this should return a Map.Entry whose
        //    key is an Object[] of the map's keys and whose value is an
        //    Object[] of the map's values.
        // ------------------------------------------------------------
        Entry<Object[], Object[]> entry = jo.asTwoArrays();

        // ------------------------------------------------------------
        // 3) Verify the returned arrays contain the expected data.
        // ------------------------------------------------------------
        Object[] expectedKeys   = new Object[] { "first", "second" };
        Object[] expectedValues = new Object[] { 10, "value" };

        assertArrayEquals("Returned key array does not match expected keys",
                expectedKeys, entry.getKey());

        assertArrayEquals("Returned value array does not match expected values",
                expectedValues, entry.getValue());

        // ------------------------------------------------------------
        // 4) Verify the side‑effect: the internal jsonStore map is now
        //    empty and the private fields 'keys' and 'items' hold the
        //    same arrays that were returned.
        // ------------------------------------------------------------
        // jsonStore – the map that originally held the entries
        Field jsonStoreField = JsonObject.class.getDeclaredField("jsonStore");
        jsonStoreField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<?,?> jsonStore = (Map<?,?>) jsonStoreField.get(jo);
        assertTrue("jsonStore should be empty after asTwoArrays()", jsonStore.isEmpty());

        // keys – the private Object[] field that stores the keys
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        Object[] internalKeys = (Object[]) keysField.get(jo);
        assertSame("The keys array returned by asTwoArrays() must be the same instance stored internally",
                internalKeys, entry.getKey());

        // items – the private Object[] field that stores the values
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        Object[] internalItems = (Object[]) itemsField.get(jo);
        assertSame("The values array returned by asTwoArrays() must be the same instance stored internally",
                internalItems, entry.getValue());
    }
}
