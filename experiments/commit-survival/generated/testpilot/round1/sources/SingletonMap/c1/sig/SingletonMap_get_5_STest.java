// Use this package and copy the imports your test needs.
package com.cedarsoftware.io.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// com.cedarsoftware.io.util.SingletonMap
// public V get(Object key)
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

        // Null key handling
        SingletonMap<String, String> nullKeyMap = new SingletonMap<>(null, "nullValue");
        assertEquals("nullValue", nullKeyMap.get(null));
        assertNull(nullKeyMap.get("anything"));
    }
}
