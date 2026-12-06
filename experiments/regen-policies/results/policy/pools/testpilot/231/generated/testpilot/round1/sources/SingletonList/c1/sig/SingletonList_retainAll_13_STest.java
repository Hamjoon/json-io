package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Collections;

public class SingletonList_retainAll_13_STest {

    @Test
    public void testRetainAll() {
        // Create a SingletonList containing a single element
        SingletonList<String> list = new SingletonList<>("alpha");

        // Case 1: collection contains the element – retainAll should NOT modify the list
        Collection<String> containsAlpha = Collections.singleton("alpha");
        boolean changed = list.retainAll(containsAlpha);
        assertFalse("retainAll should return false when the element is retained", changed);
        assertEquals("List size should remain 1 when element is retained", 1, list.size());
        assertEquals("The retained element should still be 'alpha'", "alpha", list.get(0));

        // Case 2: collection does NOT contain the element – retainAll should clear the list
        Collection<String> doesNotContainAlpha = Collections.singleton("beta");
        changed = list.retainAll(doesNotContainAlpha);
        assertTrue("retainAll should return true when the element is removed", changed);
        assertEquals("List size should be 0 after element is removed", 0, list.size());
        assertTrue("List should report empty after removal", list.isEmpty());

        // Verify that accessing the element now throws IndexOutOfBoundsException
        try {
            list.get(0);
            fail("Expected IndexOutOfBoundsException when accessing element of an empty SingletonList");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
