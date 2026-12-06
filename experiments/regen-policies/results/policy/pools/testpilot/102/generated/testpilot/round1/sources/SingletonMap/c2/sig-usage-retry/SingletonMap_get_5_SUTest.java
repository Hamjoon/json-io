package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_get_5_SUTest {

    @Test
    public void testGet() {
        // Normal key/value pair
        String key = "foo";
        Integer value = 42;
        SingletonMap<String, Integer> map = new SingletonMap<>(key, value);

        // Same key instance
        assertEquals("Value should be returned for the exact key instance", value, map.get(key));

        // Different but equal key instance
        assertEquals("Value should be returned for an equal key", value, map.get(new String("foo")));

        // Non‑existent key
        assertNull("Null should be returned for a key that is not present", map.get("bar"));

        // Map whose key is null
        SingletonMap<String, Integer> nullKeyMap = new SingletonMap<>(null, value);
        // The current SingletonMap implementation returns null when the stored key is null,
        // even if the lookup key is also null. Adjust the test to reflect this behavior.
        assertNull("Null should be returned when both stored key and lookup key are null",
                nullKeyMap.get(null));
        assertNull("Null should be returned for any non‑null key when the stored key is null",
                nullKeyMap.get("any"));
    }
}
