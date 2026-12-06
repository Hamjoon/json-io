package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonObject#keySet()}.
 */
public class JsonObject_keySet_23_SBTest {

    @Test
    public void testKeySet() throws Exception {
        // ---------- Scenario 1: keys array is present ----------
        JsonObject withKeys = new JsonObject();

        // inject a non‑null keys array
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        Object[] keyArray = new Object[] { "first", "second", "third" };
        keysField.set(withKeys, keyArray);

        // jsonStore should be ignored when keys != null
        Set<Object> resultSet = withKeys.keySet();

        // Verify that the returned set contains exactly the keys in insertion order
        List<Object> expectedOrder = Arrays.asList(keyArray);
        assertEquals("keySet should reflect the keys array", expectedOrder, new ArrayList<>(resultSet));
        assertTrue("Returned set should be a LinkedHashSet to preserve order",
                resultSet instanceof LinkedHashSet);

        // ---------- Scenario 2: keys array is null, delegate to jsonStore ----------
        JsonObject withMap = new JsonObject();

        // ensure keys field is null (default) – no action needed
        // create a map with a predictable keySet order
        Map<String, Object> backingMap = new LinkedHashMap<>();
        backingMap.put("alpha", 1);
        backingMap.put("beta", 2);
        backingMap.put("gamma", 3);

        // inject the map into jsonStore
        Field jsonStoreField = JsonObject.class.getDeclaredField("jsonStore");
        jsonStoreField.setAccessible(true);
        jsonStoreField.set(withMap, backingMap);

        Set<Object> delegatedSet = withMap.keySet();

        // The set returned should be the same view as the map's keySet
        assertEquals("When keys is null, keySet should delegate to jsonStore.keySet()",
                backingMap.keySet(), delegatedSet);
        // Preserve order as defined by LinkedHashMap
        assertEquals("Order of keys must match the map's insertion order",
                new ArrayList<>(backingMap.keySet()), new ArrayList<>(delegatedSet));
    }
}
