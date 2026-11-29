package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the behavior of {@link SingletonMap#putAll(Map)}.
 * <p>
 * The current implementation of {@code SingletonMap} does not allow adding
 * entries via {@code putAll}; it always throws {@link UnsupportedOperationException}.
 * This test verifies that the exception is thrown and that the map remains
 * unchanged after each attempted operation.
 * </p>
 */
public class SingletonMap_putAll_8_STest {

    @Test
    public void testPutAllThrowsUnsupportedOperationException() {
        // initial singleton map with one entry
        SingletonMap<String, Integer> singleton = new SingletonMap<>("a", 1);
        assertEquals(1, singleton.size());
        assertEquals(Integer.valueOf(1), singleton.get("a"));

        // putAll with an empty map should throw UnsupportedOperationException
        try {
            singleton.putAll(Collections.emptyMap());
            fail("Expected UnsupportedOperationException when calling putAll with an empty map");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        // map must remain unchanged
        assertEquals(1, singleton.size());
        assertEquals(Integer.valueOf(1), singleton.get("a"));

        // putAll with a single‑entry map should also throw UnsupportedOperationException
        Map<String, Integer> singleEntry = new HashMap<>();
        singleEntry.put("b", 2);
        try {
            singleton.putAll(singleEntry);
            fail("Expected UnsupportedOperationException when calling putAll with a single entry");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        // map must still be unchanged
        assertEquals(1, singleton.size());
        assertEquals(Integer.valueOf(1), singleton.get("a"));
        assertNull(singleton.get("b"));

        // putAll with more than one entry should also throw UnsupportedOperationException
        Map<String, Integer> multiEntry = new HashMap<>();
        multiEntry.put("c", 3);
        multiEntry.put("d", 4);
        try {
            singleton.putAll(multiEntry);
            fail("Expected UnsupportedOperationException when calling putAll with multiple entries");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
        // map must still be unchanged
        assertEquals(1, singleton.size());
        assertEquals(Integer.valueOf(1), singleton.get("a"));
        assertNull(singleton.get("c"));
        assertNull(singleton.get("d"));
    }
}
