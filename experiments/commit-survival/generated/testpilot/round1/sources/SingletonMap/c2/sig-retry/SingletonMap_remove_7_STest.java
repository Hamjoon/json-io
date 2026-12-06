package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_remove_7_STest {

    @Test
    public void testRemoveUnsupportedOperation() {
        // --- Scenario 1: attempt to remove the existing key --------------------
        SingletonMap<String, Integer> map = new SingletonMap<>("foo", 123);

        // remove must throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> map.remove("foo"));

        // the map must remain unchanged
        assertEquals(Integer.valueOf(123), map.get("foo"));
        assertEquals(1, map.size());
        assertFalse(map.isEmpty());

        // subsequent remove on the same key must also throw the exception
        assertThrows(UnsupportedOperationException.class, () -> map.remove("foo"));

        // --- Scenario 2: attempt to remove a non‑present key -------------------
        SingletonMap<String, String> map2 = new SingletonMap<>("bar", "value");

        // removing a different key must also throw the exception
        assertThrows(UnsupportedOperationException.class, () -> map2.remove("baz"));

        // the map must remain unchanged
        assertEquals("value", map2.get("bar"));
        assertEquals(1, map2.size());
        assertFalse(map2.isEmpty());
    }
}
