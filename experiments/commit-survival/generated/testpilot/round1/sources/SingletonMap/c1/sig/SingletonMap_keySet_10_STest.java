package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Tests for {@link SingletonMap#keySet()}.
 */
public class SingletonMap_keySet_10_STest {

    @Test
    public void testKeySet() {
        // Arrange: create a SingletonMap with a known key/value
        String key = "onlyKey";
        Integer value = 42;
        SingletonMap<String, Integer> map = new SingletonMap<>(key, value);

        // Act: obtain the key set
        Set<String> keySet = map.keySet();

        // Assert: the set contains exactly one element, the key we supplied
        assertNotNull("keySet should not be null", keySet);
        assertEquals("keySet should contain exactly one element", 1, keySet.size());
        assertTrue("keySet should contain the supplied key", keySet.contains(key));
        assertFalse("keySet should not contain an unrelated key", keySet.contains("otherKey"));

        // Verify iterator behavior
        Iterator<String> it = keySet.iterator();
        assertTrue("Iterator should have a next element", it.hasNext());
        String iteratedKey = it.next();
        assertEquals("Iterated key should be the supplied key", key, iteratedKey);
        assertFalse("Iterator should have no further elements", it.hasNext());
        try {
            it.next();
            fail("Calling next() when no elements remain should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // Verify that the set is unmodifiable (attempt to add/remove should throw)
        try {
            keySet.add("newKey");
            fail("Adding to the keySet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            keySet.remove(key);
            fail("Removing from the keySet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify that clear also throws
        try {
            keySet.clear();
            fail("Clearing the keySet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
