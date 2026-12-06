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
        SingletonMap<String, Integer> map = new SingletonMap<>("alpha", 1);

        // Act: obtain the key set view
        Set<String> keySet = map.keySet();

        // Assert: the set contains exactly one element – the key we supplied
        assertEquals("keySet should contain exactly one element", 1, keySet.size());
        assertTrue("keySet should contain the key \"alpha\"", keySet.contains("alpha"));
        assertFalse("keySet should not contain an unrelated key", keySet.contains("beta"));
        assertThat("keySet should contain the expected element in order", keySet, Matchers.contains("alpha"));

        // Verify iterator behavior
        Iterator<String> it = keySet.iterator();
        assertTrue("Iterator should have a next element", it.hasNext());
        assertEquals("Iterator should return the correct key", "alpha", it.next());
        assertFalse("Iterator should be exhausted after one element", it.hasNext());

        // The key set returned by a SingletonMap is expected to be immutable.
        // Attempting to modify it should throw UnsupportedOperationException.
        try {
            keySet.remove("alpha");
            fail("Removing from the keySet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        try {
            keySet.add("beta");
            fail("Adding to the keySet should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }
}
