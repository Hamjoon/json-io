package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.AbstractMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class JsonObject_entrySet_27_SBTest {

    @Test
    public void testEntrySet() throws Exception {
        // Create a JsonObject instance
        JsonObject jo = new JsonObject();

        // ------------------------------------------------------------
        // Force the internal representation to use the "keys"/"items"
        // arrays (the fast path) by setting them via reflection.
        // ------------------------------------------------------------
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        Object[] keys = new Object[] { "x", "y", "z" };
        keysField.set(jo, keys);

        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        Object[] items = new Object[] { 100, 200, null };
        itemsField.set(jo, items);

        // Ensure the fallback map is null so the keys/items branch is taken.
        Field jsonStoreField = JsonObject.class.getDeclaredField("jsonStore");
        jsonStoreField.setAccessible(true);
        jsonStoreField.set(jo, null);

        // ------------------------------------------------------------
        // Invoke entrySet() and verify its contents and behaviour.
        // ------------------------------------------------------------
        Set<Map.Entry<Object, Object>> entrySet = jo.entrySet();
        assertEquals("Entry set should contain three entries", 3, entrySet.size());

        Iterator<Map.Entry<Object, Object>> it = entrySet.iterator();

        // First entry
        Map.Entry<Object, Object> e0 = it.next();
        assertEquals("First key", "x", e0.getKey());
        assertEquals("First value", 100, e0.getValue());

        // Mutate the value via setValue and verify the mutation propagates
        Object oldValue = e0.setValue(999);
        assertEquals("setValue should return the previous value", 100, oldValue);
        assertEquals("Value after setValue", 999, e0.getValue());

        // Verify the underlying items array was updated
        Object[] itemsAfter = (Object[]) itemsField.get(jo);
        assertEquals("Underlying array should reflect the new value", 999, itemsAfter[0]);

        // Equality / hashCode contract for the entry
        Map.Entry<Object, Object> compare = new AbstractMap.SimpleEntry<>("x", 999);
        assertTrue("Entry should be equal to an equivalent SimpleEntry", e0.equals(compare));
        assertEquals("Hash codes should match for equal entries", e0.hashCode(), compare.hashCode());

        // Second entry
        Map.Entry<Object, Object> e1 = it.next();
        assertEquals("Second key", "y", e1.getKey());
        assertEquals("Second value", 200, e1.getValue());

        // Third entry (null value)
        Map.Entry<Object, Object> e2 = it.next();
        assertEquals("Third key", "z", e2.getKey());
        assertNull("Third value should be null", e2.getValue());
    }
}
