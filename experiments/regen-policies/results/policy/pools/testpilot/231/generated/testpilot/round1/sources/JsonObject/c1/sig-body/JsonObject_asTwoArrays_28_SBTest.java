package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.AbstractMap;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonObject_asTwoArrays_28_SBTest {

    @Test
    public void testAsTwoArrays() throws Exception {
        // ------------------------------------------------------------
        // 1. jsonStore populated, keys/items null -> should be converted
        // ------------------------------------------------------------
        JsonObject jo1 = new JsonObject();

        // inject a LinkedHashMap into the private jsonStore field
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        LinkedHashMap<String, Object> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", "two");
        storeField.set(jo1, map);

        // ensure keys/items are null
        Field keysField = JsonObject.class.getDeclaredField("keys");
        Field itemsField = JsonObject.class.getDeclaredField("items");
        keysField.setAccessible(true);
        itemsField.setAccessible(true);
        keysField.set(jo1, null);
        itemsField.set(jo1, null);

        // call asTwoArrays()
        Map.Entry<Object[], Object[]> entry1 = jo1.asTwoArrays();

        // verify the returned arrays contain the same data in insertion order
        Object[] expectedKeys = {"a", "b"};
        Object[] expectedValues = {1, "two"};
        assertArrayEquals("Keys array should match jsonStore keys", expectedKeys, entry1.getKey());
        assertArrayEquals("Values array should match jsonStore values", expectedValues, entry1.getValue());

        // jsonStore must be cleared after conversion
        @SuppressWarnings("unchecked")
        Map<String, Object> clearedStore = (Map<String, Object>) storeField.get(jo1);
        assertTrue("jsonStore should be cleared after conversion", clearedStore.isEmpty());

        // ------------------------------------------------------------
        // 2. keys/items already set and balanced -> should be returned unchanged
        // ------------------------------------------------------------
        JsonObject jo2 = new JsonObject();

        // set keys and items directly
        Object[] keys = {"x", "y", "z"};
        Object[] items = {10, 20, 30};
        keysField.set(jo2, keys);
        itemsField.set(jo2, items);

        // jsonStore empty (default)
        Map.Entry<Object[], Object[]> entry2 = jo2.asTwoArrays();

        // the same array instances should be returned (identity)
        assertSame("Returned keys array should be the same instance", keys, entry2.getKey());
        assertSame("Returned items array should be the same instance", items, entry2.getValue());

        // ------------------------------------------------------------
        // 3. unbalanced keys/items -> should throw JsonIoException
        // ------------------------------------------------------------
        JsonObject jo3 = new JsonObject();

        // set unbalanced arrays
        Object[] badKeys = {"onlyKey"};
        Object[] badItems = {"value1", "value2"};
        keysField.set(jo3, badKeys);
        itemsField.set(jo3, badItems);

        try {
            jo3.asTwoArrays();
            fail("Expected JsonIoException due to unbalanced @keys/@items");
        } catch (JsonIoException ex) {
            // expected exception, verify message contains hint about length mismatch
            assertTrue("Exception message should mention length mismatch",
                    ex.getMessage().contains("@keys and @items must be same length"));
        }
    }
}
