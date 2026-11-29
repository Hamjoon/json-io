package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link SingletonMap#putAll(Map)}.
 *
 * The current implementation of {@code SingletonMap} does not allow any
 * {@code putAll} operation – even when the supplied map contains the same
 * key as the existing entry.  Therefore both scenarios must result in an
 * {@link UnsupportedOperationException}.  The test verifies that the
 * exception is thrown and that the original entry remains unchanged.
 */
public class SingletonMap_putAll_8_STest {

    @Test
    public void testPutAllWithDifferentKey() {
        // Create a SingletonMap with a single entry.
        SingletonMap<String, Integer> singleton = new SingletonMap<>("key1", 1);

        // Map that contains a *different* key.
        Map<String, Integer> differentKeyMap = new HashMap<>();
        differentKeyMap.put("key2", 2);

        try {
            singleton.putAll(differentKeyMap);
            fail("Expected UnsupportedOperationException when adding a different key to a SingletonMap");
        } catch (UnsupportedOperationException e) {
            // Expected – SingletonMap does not support putAll at all.
        }

        // Verify that the original entry is still intact.
        assertEquals(Integer.valueOf(1), singleton.get("key1"));
        assertEquals(1, singleton.size());
    }

    @Test
    public void testPutAllWithSameKey() {
        // Create a SingletonMap with a single entry.
        SingletonMap<String, Integer> singleton = new SingletonMap<>("key1", 1);

        // Map that contains the *same* key but a different value.
        Map<String, Integer> sameKeyMap = new HashMap<>();
        sameKeyMap.put("key1", 42);

        try {
            singleton.putAll(sameKeyMap);
            fail("Expected UnsupportedOperationException when using putAll even with the same key");
        } catch (UnsupportedOperationException e) {
            // Expected – putAll is not supported regardless of key equality.
        }

        // The map should still contain only the original entry.
        assertEquals(Integer.valueOf(1), singleton.get("key1"));
        assertEquals(1, singleton.size());
    }
}
