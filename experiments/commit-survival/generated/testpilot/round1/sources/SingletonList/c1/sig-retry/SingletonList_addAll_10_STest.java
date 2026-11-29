package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class SingletonList_addAll_10_STest {

    /**
     * Verify that {@code addAll} is not supported by {@link SingletonList}
     * and throws {@link UnsupportedOperationException}.
     */
    @Test
    public void testAddAllUnsupported() {
        SingletonList<String> list = new SingletonList<>();
        Collection<String> items = Arrays.asList("one", "two");

        try {
            list.addAll(items);
            fail("Expected UnsupportedOperationException when calling addAll on SingletonList");
        } catch (UnsupportedOperationException e) {
            // expected – test passes
        }
    }

    /**
     * Verify that a single element can be added to an empty {@link SingletonList}
     * and that subsequent attempts to add more elements (including via {@code addAll})
     * are rejected.
     */
    @Test
    public void testAddSingleElementAndRejectFurtherAdds() {
        // add the first (and only) element – this is allowed
        SingletonList<String> list = new SingletonList<>();
        assertTrue("add should succeed on an empty SingletonList", list.add("first"));
        assertEquals("Size should be 1 after adding the element", 1, list.size());
        assertEquals("Element should be the one that was added", "first", list.get(0));

        // trying to add another element directly should fail
        try {
            list.add("second");
            fail("Expected UnsupportedOperationException when adding a second element");
        } catch (UnsupportedOperationException e) {
            // expected
        }

        // trying to add a collection should also fail
        try {
            list.addAll(Collections.singletonList("second"));
            fail("Expected UnsupportedOperationException when calling addAll after the list already contains an element");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }
}
