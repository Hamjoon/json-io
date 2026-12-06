package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class JsonObject_entrySet_27_SBTest {

    @Test
    public void testEntrySet() throws Exception {
        // Arrange – create a JsonObject and inject keys/items arrays via reflection
        JsonObject jsonObject = new JsonObject();

        Object[] keys = new Object[]{"first", "second", "third"};
        Object[] items = new Object[]{1, "two", 3.0};

        // Set the private fields 'keys' and 'items' (they are package‑private in the source snippet)
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        keysField.set(jsonObject, keys);

        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        itemsField.set(jsonObject, items);

        // Act – obtain the entry set
        Set<Map.Entry<Object, Object>> entrySet = jsonObject.entrySet();

        // Assert – size and order are preserved
        assertEquals("Entry set size should match number of keys", keys.length, entrySet.size());

        List<Object> observedKeys = new ArrayList<>();
        List<Object> observedValues = new ArrayList<>();
        for (Map.Entry<Object, Object> e : entrySet) {
            observedKeys.add(e.getKey());
            observedValues.add(e.getValue());
        }

        assertEquals("Keys order must be preserved", Arrays.asList(keys), observedKeys);
        assertEquals("Values order must be preserved", Arrays.asList(items), observedValues);

        // Modify a value through the entry and verify the underlying array changes
        Map.Entry<Object, Object> firstEntry = entrySet.iterator().next();
        Object oldValue = firstEntry.setValue(99);
        assertEquals("Old value should be the original first item", 1, oldValue);

        // Verify the items array now contains the new value
        Object[] itemsAfter = (Object[]) itemsField.get(jsonObject);
        assertEquals("First item should be updated to 99", 99, itemsAfter[0]);

        // Verify that the entry set reflects the updated value
        Map.Entry<Object, Object> refreshedFirst = entrySet.iterator().next();
        assertEquals("Entry value should reflect the updated value", 99, refreshedFirst.getValue());
    }
}
