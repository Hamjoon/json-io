package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class JsonObject_keySet_25_SBTest {

    @Test
    public void testKeySet() throws Exception {
        // Create a fresh JsonObject instance
        JsonObject obj = new JsonObject();

        // -----------------------------------------------------------------
        // Scenario 1: the internal 'keys' array is non‑null.
        // -----------------------------------------------------------------
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        Object[] keysArray = new Object[]{"alpha", "beta", "gamma"};
        keysField.set(obj, keysArray);

        // Ensure jsonStore is present (it will be ignored because keys != null)
        Field jsonStoreField = JsonObject.class.getDeclaredField("jsonStore");
        jsonStoreField.setAccessible(true);
        jsonStoreField.set(obj, new HashMap<>());

        Set<Object> keySetFromKeys = obj.keySet();

        // Verify that the set contains exactly the keys from the array,
        // preserving insertion order (LinkedHashSet semantics).
        assertEquals(3, keySetFromKeys.size());
        Iterator<Object> it = keySetFromKeys.iterator();
        assertEquals("alpha", it.next());
        assertEquals("beta", it.next());
        assertEquals("gamma", it.next());

        // -----------------------------------------------------------------
        // Scenario 2: the internal 'keys' array is null, so jsonStore is used.
        // -----------------------------------------------------------------
        keysField.set(obj, null); // simulate the case where keys == null

        // Populate jsonStore with a predictable ordering map.
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("one", 1);
        map.put("two", 2);
        jsonStoreField.set(obj, map);

        Set<Object> keySetFromStore = obj.keySet();

        // The returned set should be exactly the keySet of the map.
        assertEquals(map.keySet(), keySetFromStore);

        // Verify order is preserved (LinkedHashMap guarantees insertion order).
        Iterator<Object> it2 = keySetFromStore.iterator();
        assertEquals("one", it2.next());
        assertEquals("two", it2.next());
    }
}
