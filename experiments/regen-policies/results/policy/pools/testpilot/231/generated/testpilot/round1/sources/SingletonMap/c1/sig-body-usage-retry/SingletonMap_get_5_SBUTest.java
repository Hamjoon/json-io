package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_get_5_SBUTest {

    @Test
    public void testGet() {
        // Create a SingletonMap with a known key/value pair
        SingletonMap<String, Integer> map = new SingletonMap<>("key1", 123);

        // The same key should return the stored value
        assertEquals(Integer.valueOf(123), map.get("key1"));

        // A different key must return null
        assertNull(map.get("differentKey"));

        // A null key must also return null (unless the stored key itself is null)
        assertNull(map.get(null));

        // Verify that a map whose stored key is null behaves correctly
        SingletonMap<String, String> nullKeyMap = new SingletonMap<>(null, "nullValue");
        // The current SingletonMap implementation does not support null keys,
        // so a lookup with null returns null even if the stored key is null.
        assertNull(nullKeyMap.get(null));
        assertNull(nullKeyMap.get("anyOtherKey"));
    }
}
