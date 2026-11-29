package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import static org.junit.Assert.*;

public class SingletonSet_retainAll_11_STest {

    @Test
    public void testRetainAllThrowsUnsupportedOperationException() {
        // Create a SingletonSet containing a single element "alpha"
        SingletonSet<String> set = new SingletonSet<>("alpha");

        // 1) retainAll with a collection that contains the element
        Collection<String> containing = Arrays.asList("alpha", "beta", "gamma");
        try {
            set.retainAll(containing);
            fail("Expected UnsupportedOperationException when calling retainAll on SingletonSet");
        } catch (UnsupportedOperationException e) {
            // expected
        }

        // 2) retainAll with a collection that does NOT contain the element
        Collection<String> notContaining = Arrays.asList("beta", "gamma", "delta");
        try {
            set.retainAll(notContaining);
            fail("Expected UnsupportedOperationException when calling retainAll on SingletonSet");
        } catch (UnsupportedOperationException e) {
            // expected
        }

        // 3) retainAll with an empty collection
        List<String> empty = Arrays.asList();
        try {
            set.retainAll(empty);
            fail("Expected UnsupportedOperationException when calling retainAll on SingletonSet");
        } catch (UnsupportedOperationException e) {
            // expected
        }

        // Verify that the set is still unchanged after the failed operations
        assertTrue("Set should still contain the original element", set.contains("alpha"));
        assertEquals("Set size should remain 1", 1, set.size());
    }
}
