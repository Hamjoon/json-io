package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import static org.junit.Assert.*;

public class SingletonSet_retainAll_11_STest {

    @Test
    public void testRetainAll() {
        // Create a SingletonSet containing a single element "alpha"
        SingletonSet<String> set = new SingletonSet<>("alpha");

        // 1) retainAll with a collection that contains the element -> no change
        Collection<String> containing = Arrays.asList("alpha", "beta", "gamma");
        boolean changedWhenContained = set.retainAll(containing);
        assertFalse("retainAll should return false when the element is retained", changedWhenContained);
        assertTrue("Set should still contain the original element", set.contains("alpha"));
        assertEquals("Set size should remain 1", 1, set.size());

        // 2) retainAll with a collection that does NOT contain the element -> set becomes empty
        Collection<String> notContaining = Arrays.asList("beta", "gamma", "delta");
        boolean changedWhenNotContained = set.retainAll(notContaining);
        assertTrue("retainAll should return true when the element is removed", changedWhenNotContained);
        assertFalse("Set should no longer contain the original element", set.contains("alpha"));
        assertEquals("Set size should be 0 after removal", 0, set.size());

        // 3) retainAll with an empty collection -> set becomes empty (already empty, no change)
        List<String> empty = Arrays.asList();
        boolean changedWhenEmpty = set.retainAll(empty);
        assertFalse("retainAll on an already empty set should return false", changedWhenEmpty);
        assertEquals("Set should remain empty", 0, set.size());
    }
}
