package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Iterator;

/**
 * Tests for {@link SingletonSet#clear()}.
 */
public class SingletonSet_clear_13_STest {

    @Test
    public void testClear() {
        // Arrange: create a SingletonSet containing a single element.
        String element = "singleton-element";
        SingletonSet<String> set = new SingletonSet<>(element);

        // Pre‑condition checks: the set should contain the element and have size 1.
        assertEquals("Set should initially have size 1", 1, set.size());
        assertFalse("Set should not be empty initially", set.isEmpty());
        assertTrue("Set should contain the element before clear", set.contains(element));

        // The iterator should return exactly one element.
        Iterator<String> itBefore = set.iterator();
        assertTrue("Iterator should have a next element before clear", itBefore.hasNext());
        assertEquals("Iterator should return the correct element before clear", element, itBefore.next());
        assertFalse("Iterator should be exhausted after one element before clear", itBefore.hasNext());

        // Act: attempt to clear the set and expect an UnsupportedOperationException.
        try {
            set.clear();
            fail("Expected UnsupportedOperationException when calling clear() on a SingletonSet");
        } catch (UnsupportedOperationException expected) {
            // Expected exception – do nothing.
        }

        // Post‑condition checks: the set should remain unchanged.
        assertEquals("Set should still have size 1 after failed clear", 1, set.size());
        assertFalse("Set should not be empty after failed clear", set.isEmpty());
        assertTrue("Set should still contain the element after failed clear", set.contains(element));

        // The iterator after the failed clear should still return the element.
        Iterator<String> itAfter = set.iterator();
        assertTrue("Iterator should have a next element after failed clear", itAfter.hasNext());
        assertEquals("Iterator should return the correct element after failed clear", element, itAfter.next());
        assertFalse("Iterator should be exhausted after one element after failed clear", itAfter.hasNext());
    }
}
