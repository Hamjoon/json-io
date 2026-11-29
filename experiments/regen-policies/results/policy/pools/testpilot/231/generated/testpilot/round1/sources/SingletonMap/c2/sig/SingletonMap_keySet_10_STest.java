package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;
import java.util.Iterator;

/**
 * Tests for {@link SingletonMap#keySet()}.
 */
public class SingletonMap_keySet_10_STest {

    @Test
    public void testKeySet() {
        // Arrange: create a SingletonMap with a known key/value pair
        SingletonMap<String, String> map = new SingletonMap<>("alpha", "omega");

        // Act: obtain the key set
        Set<String> keySet = map.keySet();

        // Assert: the set contains exactly the single key
        assertEquals("keySet should contain exactly one element", 1, keySet.size());
        assertTrue("keySet should contain the map's key", keySet.contains("alpha"));
        assertFalse("keySet should not contain an unrelated key", keySet.contains("beta"));

        // Assert: the iterator yields the expected key
        Iterator<String> it = keySet.iterator();
        assertTrue("Iterator should have a next element", it.hasNext());
        assertEquals("Iterator should return the map's key", "alpha", it.next());
        assertFalse("Iterator should be exhausted after one element", it.hasNext());

        // Assert: the set is immutable – attempts to modify it throw UnsupportedOperationException
        try {
            keySet.add("gamma");
            fail("Adding to the keySet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        try {
            keySet.remove("alpha");
            fail("Removing from the keySet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // Additional Hamcrest check for readability
        assertThat("Hamcrest matcher should confirm the single key", keySet, Matchers.contains("alpha"));
    }
}
