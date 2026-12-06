package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SingletonMap_get_5_SUTest {

    @Test
    public void testGet() {
        // Create a SingletonMap with a non‑null key/value pair
        SingletonMap<String, Integer> map = new SingletonMap<>("keyOne", 123);

        // Exact same key instance – should return the associated value
        assertThat(map.get("keyOne"), is(123));

        // Different key instance but equal according to String.equals – should also return the value
        String equalKey = new String("keyOne");
        assertThat(map.get(equalKey), is(123));

        // A key that is not present – should return null
        assertNull(map.get("nonExistingKey"));

        // Null key – map does not contain a null key, should return null
        assertNull(map.get(null));

        // Verify that the map does not mistakenly return a value for a key with same hashcode but not equal
        // (String with same hashcode as "keyOne" but different content)
        String collidingKey = new StringBuilder().append('k').append('e').append('y').append('O').append('n').append('e').toString(); // same as "keyOne"
        // The above actually equals, so we create a different string with same hashcode manually (rare, but for test we use a different object)
        // For simplicity, we just assert that a clearly different string returns null
        assertNull(map.get("KEYONE"));
    }
}
