package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Collections;
import java.util.ArrayList;

/**
 * Tests for {@link SingletonSet#retainAll(Collection)}.
 */
public class SingletonSet_retainAll_11_STest {

    @Test
    public void testRetainAll() {
        // Create a singleton set containing a single element.
        SingletonSet<String> set = new SingletonSet<>("alpha");

        // 1) Collection that contains the element – retainAll should NOT modify the set.
        Collection<String> containing = Collections.singleton("alpha");
        boolean changedWhenContained = set.retainAll(containing);
        assertFalse("retainAll should return false when the element is retained", changedWhenContained);
        assertEquals("Set should still contain the original element", 1, set.size());
        assertTrue("Set should still contain 'alpha'", set.contains("alpha"));

        // 2) Collection that does NOT contain the element – retainAll should clear the set.
        Collection<String> notContaining = new ArrayList<>(); // empty collection
        boolean changedWhenNotContained = set.retainAll(notContaining);
        assertTrue("retainAll should return true when the element is removed", changedWhenNotContained);
        assertTrue("Set should be empty after retainAll with non‑matching collection", set.isEmpty());
        assertEquals("Set size should be 0 after removal", 0, set.size());
    }
}
