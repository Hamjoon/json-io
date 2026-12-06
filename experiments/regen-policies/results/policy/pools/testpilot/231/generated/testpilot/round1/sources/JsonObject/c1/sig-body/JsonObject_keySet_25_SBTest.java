package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.*;

public class JsonObject_keySet_25_SBTest {

    @Test
    public void testKeySet() throws Exception {
        // Create a JsonObject instance (uses default constructor)
        JsonObject jsonObject = new JsonObject();

        // -------------------------------------------------
        // Scenario 1: the internal 'keys' array is non‑null
        // -------------------------------------------------
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        String[] keysArray = new String[] { "alpha", "beta", "gamma" };
        keysField.set(jsonObject, keysArray);

        Set<Object> keySetFromKeys = jsonObject.keySet();

        // Expected: a LinkedHashSet preserving the order of the keys array
        Set<Object> expectedFromKeys = new LinkedHashSet<>(Arrays.asList(keysArray));
        assertEquals("When 'keys' is set, keySet() should return a LinkedHashSet of those keys",
                     expectedFromKeys, keySetFromKeys);
        assertTrue("Result should be an instance of LinkedHashSet",
                   keySetFromKeys instanceof LinkedHashSet);

        // -------------------------------------------------
        // Scenario 2: the internal 'keys' array is null,
        //               keySet() should delegate to jsonStore.keySet()
        // -------------------------------------------------
        // Set 'keys' to null
        keysField.set(jsonObject, null);

        // Prepare a mock jsonStore (use a real LinkedHashMap for deterministic ordering)
        Field jsonStoreField = JsonObject.class.getDeclaredField("jsonStore");
        jsonStoreField.setAccessible(true);
        Map<Object, Object> mockStore = new LinkedHashMap<>();
        mockStore.put("one", 1);
        mockStore.put("two", 2);
        jsonStoreField.set(jsonObject, mockStore);

        Set<Object> keySetFromStore = jsonObject.keySet();

        assertEquals("When 'keys' is null, keySet() should delegate to jsonStore.keySet()",
                     mockStore.keySet(), keySetFromStore);
    }
}
