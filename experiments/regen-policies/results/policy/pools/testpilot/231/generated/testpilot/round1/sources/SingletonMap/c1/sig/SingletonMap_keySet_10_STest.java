package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Iterator;

public class SingletonMap_keySet_10_STest {

    @Test
    public void testKeySet() {
        // Arrange: create a SingletonMap with a single entry
        String key = "myKey";
        Integer value = 42;
        SingletonMap<String, Integer> map = new SingletonMap<>(key, value);

        // Act: obtain the key set
        Set<String> keySet = map.keySet();

        // Assert: the set contains exactly the single key
        assertEquals("keySet should contain exactly one element", 1, keySet.size());
        assertTrue("keySet should contain the original key", keySet.contains(key));
        assertFalse("keySet should not contain an unrelated key", keySet.contains("otherKey"));

        // Assert: iterator yields the key and then ends
        Iterator<String> iterator = keySet.iterator();
        assertTrue("Iterator should have a next element", iterator.hasNext());
        assertEquals("Iterator should return the original key", key, iterator.next());
        assertFalse("Iterator should be exhausted after one element", iterator.hasNext());

        // Assert: the key set is unmodifiable (add/remove should throw)
        try {
            keySet.add("newKey");
            fail("Adding to the keySet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }

        try {
            keySet.remove(key);
            fail("Removing from the keySet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behavior
        }
    }
}
