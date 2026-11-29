package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Iterator;

/**
 * Tests for {@link SingletonMap#keySet()}.
 */
public class SingletonMap_keySet_10_STest {

    @Test
    public void testKeySet() {
        // Arrange: create a SingletonMap with a known key/value pair
        String expectedKey = "myKey";
        Integer expectedValue = 123;
        SingletonMap<String, Integer> map = new SingletonMap<>(expectedKey, expectedValue);

        // Act: obtain the key set
        Set<String> keySet = map.keySet();

        // Assert: the set contains exactly one element – the key we supplied
        assertEquals("keySet should contain exactly one element", 1, keySet.size());
        assertTrue("keySet should contain the expected key", keySet.contains(expectedKey));
        assertFalse("keySet should not contain an unrelated key", keySet.contains("otherKey"));

        // Verify iterator behavior
        Iterator<String> it = keySet.iterator();
        assertTrue("Iterator should have a next element", it.hasNext());
        assertEquals("Iterator should return the expected key", expectedKey, it.next());
        assertFalse("Iterator should be exhausted after one element", it.hasNext());

        // Verify that the set is unmodifiable (SingletonMap is immutable)
        try {
            keySet.add("newKey");
            fail("keySet.add should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        try {
            keySet.remove(expectedKey);
            fail("keySet.remove should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
    }
}
