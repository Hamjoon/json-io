package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link SingletonMap#putAll(Map)}.
 */
public class SingletonMap_putAll_8_STest {

    @Test
    public void testPutAll() {
        // Create a SingletonMap with a single entry.
        SingletonMap<String, Integer> singleton = new SingletonMap<>("key1", 1);

        // -----------------------------------------------------------------
        // 1) putAll with a map that contains a *different* key should fail
        //    because a SingletonMap can hold only one entry.
        // -----------------------------------------------------------------
        Map<String, Integer> differentKeyMap = new HashMap<>();
        differentKeyMap.put("key2", 2);

        try {
            singleton.putAll(differentKeyMap);
            fail("Expected UnsupportedOperationException when adding a different key to a SingletonMap");
        } catch (UnsupportedOperationException | IllegalStateException e) {
            // Expected – the exact exception type depends on the implementation,
            // but it must indicate that the operation is not supported.
        }

        // Verify that the original entry is still intact.
        assertEquals(Integer.valueOf(1), singleton.get("key1"));
        assertEquals(1, singleton.size());

        // -----------------------------------------------------------------
        // 2) putAll with a map that contains the *same* key should replace the value.
        // -----------------------------------------------------------------
        Map<String, Integer> sameKeyMap = new HashMap<>();
        sameKeyMap.put("key1", 42);

        // This should succeed and update the existing value.
        singleton.putAll(sameKeyMap);

        // The map should still contain only one entry, with the new value.
        assertEquals(Integer.valueOf(42), singleton.get("key1"));
        assertEquals(1, singleton.size());
    }
}
