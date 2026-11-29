package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.ArrayList;
import java.util.List;
import java.util.Collection;

/**
 * Tests for {@link SingletonList#removeAll(Collection)}.
 */
public class SingletonList_removeAll_12_STest {

    @Test
    public void testRemoveAll() {
        // Case 1: collection contains the sole element -> removal should occur
        SingletonList<String> list = new SingletonList<>("alpha");
        Collection<String> containsAlpha = Collections.singleton("alpha");
        boolean changed = list.removeAll(containsAlpha);
        assertTrue("removeAll should return true when element is removed", changed);
        assertEquals("List should be empty after removal", 0, list.size());

        // Re‑apply removeAll on the now‑empty list – should return false
        boolean changedAgain = list.removeAll(containsAlpha);
        assertFalse("removeAll on an empty list should return false", changedAgain);
        assertEquals("List should remain empty", 0, list.size());

        // Case 2: collection does NOT contain the element -> no removal
        SingletonList<String> list2 = new SingletonList<>("beta");
        Collection<String> containsGamma = Collections.singleton("gamma");
        boolean unchanged = list2.removeAll(containsGamma);
        assertFalse("removeAll should return false when element is not present", unchanged);
        assertEquals("List should still contain its element", 1, list2.size());
        assertEquals("The element should remain unchanged", "beta", list2.get(0));

        // Case 3: empty collection -> no removal
        SingletonList<String> list3 = new SingletonList<>("delta");
        Collection<String> empty = Collections.emptyList();
        boolean unchangedEmpty = list3.removeAll(empty);
        assertFalse("removeAll with an empty collection should return false", unchangedEmpty);
        assertEquals("List should still contain its element", 1, list3.size());
        assertEquals("The element should remain unchanged", "delta", list3.get(0));
    }
}
