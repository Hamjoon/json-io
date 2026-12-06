package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonMap_get_5_STest {

    @Test
    public void testGet() {
        // Normal key/value pair
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 42);
        assertEquals(Integer.valueOf(42), map.get("key"));
        assertNull(map.get("different"));

        // Equality should be based on .equals(), not identity
        String keyCopy = new String("key");
        assertEquals(Integer.valueOf(42), map.get(keyCopy));

        // Null key handling – SingletonMap does not support null keys, get should return null
        SingletonMap<String, String> nullKeyMap = new SingletonMap<>(null, "nullValue");
        assertNull(nullKeyMap.get(null));
        assertNull(nullKeyMap.get("anything"));
    }
}
