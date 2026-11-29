package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Collections;

public class SingletonSet_retainAll_11_STest {

    @Test
    public void testRetainAll() {
        // Case 1: the collection contains the singleton element – retainAll should not succeed (immutable)
        SingletonSet<String> set = new SingletonSet<>("alpha");
        Collection<String> containing = Collections.singleton("alpha");
        try {
            set.retainAll(containing);
            fail("Expected UnsupportedOperationException when calling retainAll on an immutable SingletonSet");
        } catch (UnsupportedOperationException e) {
            // expected behaviour
        }
        // verify the set is unchanged
        assertTrue("Set should still contain the element after retainAll attempt", set.contains("alpha"));
        assertEquals("Set size should remain 1", 1, set.size());

        // Case 2: the collection does NOT contain the singleton element – retainAll should still fail
        SingletonSet<Integer> intSet = new SingletonSet<>(42);
        Collection<Integer> empty = Collections.emptyList();
        try {
            intSet.retainAll(empty);
            fail("Expected UnsupportedOperationException when calling retainAll on an immutable SingletonSet");
        } catch (UnsupportedOperationException e) {
            // expected behaviour
        }
        // verify the set is unchanged
        assertTrue("Set should still contain the element after retainAll attempt", intSet.contains(42));
        assertEquals("Set size should remain 1", 1, intSet.size());
    }
}
