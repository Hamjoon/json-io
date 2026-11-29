package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class SingletonMap_putAll_8_STest {

    @Test
    public void testPutAll() {
        // Create an empty SingletonMap
        SingletonMap<String, Integer> singleton = new SingletonMap<>();

        // 1. putAll with a single‑entry map – should store that entry
        Map<String, Integer> oneEntry = Collections.singletonMap("key", 42);
        singleton.putAll(oneEntry);
        assertEquals("SingletonMap should contain exactly one entry after putAll with a single‑entry map", 1, singleton.size());
        assertTrue("SingletonMap should contain the key from the supplied map", singleton.containsKey("key"));
        assertEquals("Value associated with the key should match the supplied map", Integer.valueOf(42), singleton.get("key"));

        // 2. putAll with an empty map – should leave the map unchanged (still one entry)
        Map<String, Integer> empty = Collections.emptyMap();
        singleton.putAll(empty);
        assertEquals("SingletonMap size should remain unchanged after putAll with empty map", 1, singleton.size());
        assertEquals("Value should still be the original after empty putAll", Integer.valueOf(42), singleton.get("key"));

        // 3. putAll with a multi‑entry map – SingletonMap can only hold one entry, expect IllegalArgumentException
        Map<String, Integer> multi = new HashMap<>();
        multi.put("a", 1);
        multi.put("b", 2);
        try {
            singleton.putAll(multi);
            fail("Expected IllegalArgumentException when putting a map with more than one entry into SingletonMap");
        } catch (IllegalArgumentException expected) {
            // expected exception – verify message contains hint about singleton restriction (optional)
            assertTrue("Exception message should mention singleton", expected.getMessage().toLowerCase().contains("singleton"));
        }

        // Ensure the original entry is still intact after the failed putAll
        assertEquals("SingletonMap should still contain the original entry after failed putAll", Integer.valueOf(42), singleton.get("key"));
        assertEquals("SingletonMap size should still be one after failed putAll", 1, singleton.size());
    }
}
