package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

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

        // Act: clear the set.
        set.clear();

        // Post‑condition checks: the set should now be empty.
        assertEquals("Set should have size 0 after clear", 0, set.size());
        assertTrue("Set should be empty after clear", set.isEmpty());
        assertFalse("Set should not contain the element after clear", set.contains(element));

        // The iterator after clear should be empty.
        Iterator<String> itAfter = set.iterator();
        assertFalse("Iterator should have no elements after clear", itAfter.hasNext());

        // Calling clear again should leave the set unchanged (still empty).
        set.clear();
        assertEquals("Set should remain size 0 after second clear", 0, set.size());
        assertTrue("Set should remain empty after second clear", set.isEmpty());
    }
}
