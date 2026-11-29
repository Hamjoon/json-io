package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SingletonSet_clear_13_STest {

    @Test
    public void testClear() {
        // Arrange: create a SingletonSet containing a single element
        SingletonSet<String> set = new SingletonSet<>("element");

        // Pre‑condition checks
        assertEquals("Set should contain exactly one element before clear()", 1, set.size());
        assertTrue("Set should report containing the element before clear()", set.contains("element"));
        assertFalse("Set should not be empty before clear()", set.isEmpty());

        // Act: clear the set
        set.clear();

        // Assert: the set should now be empty
        assertEquals("Set should contain no elements after clear()", 0, set.size());
        assertTrue("Set should be empty after clear()", set.isEmpty());
        assertFalse("Set should no longer contain the element after clear()", set.contains("element"));

        // Additionally verify that the iterator has no elements
        assertFalse("Iterator should have no next element after clear()", set.iterator().hasNext());
    }
}
