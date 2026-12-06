package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.Collection;
import java.util.ArrayList;

public class SingletonList_retainAll_13_STest {

    @Test
    public void testRetainAll() {
        // Create a SingletonList containing a single element "a"
        SingletonList<String> list = new SingletonList<>("a");

        // 1. retainAll with a collection that contains the element -> no change
        Collection<String> containsA = Collections.singleton("a");
        boolean changed = list.retainAll(containsA);
        assertFalse("retainAll should return false when the element is retained", changed);
        assertEquals("List size should remain 1", 1, list.size());
        assertEquals("Element should still be 'a'", "a", list.get(0));

        // 2. retainAll with a collection that does NOT contain the element -> element removed
        Collection<String> empty = Collections.emptySet();
        boolean changed2 = list.retainAll(empty);
        assertTrue("retainAll should return true when the element is removed", changed2);
        assertEquals("List should be empty after removal", 0, list.size());

        // 3. After removal, retainAll with a collection that contains the original element -> still no change
        boolean changed3 = list.retainAll(containsA);
        assertFalse("retainAll on an already empty list should return false", changed3);
        assertEquals("List should remain empty", 0, list.size());

        // 4. Passing null should throw NullPointerException
        try {
            list.retainAll(null);
            fail("retainAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected exception
        }

        // 5. Verify that the list still behaves like a normal list after the operations
        // (e.g., adding a new element via the internal constructor for further sanity)
        SingletonList<String> newList = new SingletonList<>("b");
        Collection<String> containsB = new ArrayList<>();
        containsB.add("b");
        assertTrue("retainAll should return false when element is retained", !newList.retainAll(containsB));
        assertEquals(1, newList.size());
        assertEquals("b", newList.get(0));
    }
}
