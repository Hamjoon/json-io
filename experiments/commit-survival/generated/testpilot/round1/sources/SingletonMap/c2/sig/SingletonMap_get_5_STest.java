package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SingletonMap#get(Object)}.
 */
public class SingletonMap_get_5_STest {

    @Test
    public void testGet() {
        // Create a SingletonMap with a known key/value pair.
        SingletonMap<String, Integer> map = new SingletonMap<>("key", 123);

        // The same key (by equals) should return the stored value.
        assertEquals(Integer.valueOf(123), map.get("key"));

        // A different key should return null.
        assertNull(map.get("different"));

        // A key that is equal but a different instance should also work.
        assertEquals(Integer.valueOf(123), map.get(new String("key")));

        // Null key should return null (SingletonMap does not store a null key).
        assertNull(map.get(null));

        // A key of a different type should return null.
        assertNull(map.get(42));
    }
}
