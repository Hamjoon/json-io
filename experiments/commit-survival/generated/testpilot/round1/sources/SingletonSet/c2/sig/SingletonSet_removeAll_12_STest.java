package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link SingletonSet#removeAll(java.util.Collection)}.
 */
public class SingletonSet_removeAll_12_STest {

    @Test
    public void testRemoveAll() {
        // Scenario 1: collection contains the singleton element – should be removed and method returns true
        SingletonSet<String> set = new SingletonSet<>("alpha");
        List<String> contains = Collections.singletonList("alpha");
        boolean changed = set.removeAll(contains);
        assertTrue("removeAll should return true when the element is removed", changed);
        assertTrue("Set should be empty after removal", set.isEmpty());

        // Scenario 2: collection does NOT contain the singleton element – set unchanged, method returns false
        SingletonSet<String> set2 = new SingletonSet<>("beta");
        List<String> doesNotContain = Collections.singletonList("gamma");
        boolean changed2 = set2.removeAll(doesNotContain);
        assertFalse("removeAll should return false when nothing is removed", changed2);
        assertEquals("Set size should remain 1 when element is not removed", 1, set2.size());
        assertTrue("Set should still contain the original element", set2.contains("beta"));

        // Scenario 3: passing a null collection should throw NullPointerException
        SingletonSet<String> set3 = new SingletonSet<>("delta");
        try {
            set3.removeAll(null);
            fail("removeAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
