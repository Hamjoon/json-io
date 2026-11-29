package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collection;
import java.util.Collections;

/**
 * Tests for {@link SingletonList#removeAll(java.util.Collection)}.
 */
public class SingletonList_removeAll_12_STest {

    @Test
    public void testRemoveAll() {
        // -----------------------------------------------------------------
        // Scenario 1 – the supplied collection contains the sole element.
        // -----------------------------------------------------------------
        SingletonList<String> list = new SingletonList<>("alpha");
        Collection<String> containsAlpha = Collections.singleton("alpha");

        boolean changed = list.removeAll(containsAlpha);
        assertTrue("removeAll should return true when the element is present", changed);
        assertEquals("List should be empty after removal", 0, list.size());

        // Accessing index 0 now must fail.
        try {
            list.get(0);
            fail("Expected IndexOutOfBoundsException after element removal");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }

        // -----------------------------------------------------------------
        // Scenario 2 – the supplied collection does NOT contain the element.
        // -----------------------------------------------------------------
        list = new SingletonList<>("beta");
        Collection<String> doesNotContainBeta = Collections.singleton("gamma");

        changed = list.removeAll(doesNotContainBeta);
        assertFalse("removeAll should return false when the element is absent", changed);
        assertEquals("List should still contain one element", 1, list.size());
        assertEquals("The original element must remain unchanged", "beta", list.get(0));

        // -----------------------------------------------------------------
        // Scenario 3 – null collection argument.
        // -----------------------------------------------------------------
        try {
            list.removeAll(null);
            fail("Expected NullPointerException when collection argument is null");
        } catch (NullPointerException ignored) {
            // expected
        }
    }
}
