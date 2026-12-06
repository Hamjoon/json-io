package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonObject#containsKey(Object)} covering both the
 * internal {@code keys} array path and the {@code jsonStore} delegation path.
 */
public class JsonObject_containsKey_22_SBTest {

    @Test
    public void testContainsKey() throws Exception {
        // --------------------------------------------------------------------
        // 1. When the internal 'keys' array is present, containsKey should search it.
        // --------------------------------------------------------------------
        JsonObject obj = new JsonObject();

        // Use reflection to inject a non‑null keys array.
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        Object[] keysArray = new Object[] { "alpha", "beta", "gamma" };
        keysField.set(obj, keysArray);

        // The jsonStore should be ignored in this branch, but we set it to an empty map
        // to avoid NullPointerException if the implementation ever falls back.
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        storeField.set(obj, new HashMap<>());

        // Positive matches
        assertTrue("Should find existing key 'alpha' in keys array", obj.containsKey("alpha"));
        assertTrue("Should find existing key 'beta' in keys array", obj.containsKey("beta"));
        // Negative match
        assertFalse("Should not find non‑existent key 'delta' in keys array", obj.containsKey("delta"));

        // --------------------------------------------------------------------
        // 2. When the internal 'keys' array is null, containsKey should delegate to jsonStore.
        // --------------------------------------------------------------------
        // Null out the keys array.
        keysField.set(obj, null);

        // Prepare a jsonStore with known entries.
        Map<String, Object> backingMap = new HashMap<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        storeField.set(obj, backingMap);

        // Positive matches via jsonStore
        assertTrue("Should find existing key 'one' in jsonStore", obj.containsKey("one"));
        assertTrue("Should find existing key 'two' in jsonStore", obj.containsKey("two"));
        // Negative match via jsonStore
        assertFalse("Should not find non‑existent key 'three' in jsonStore", obj.containsKey("three"));
    }
}
