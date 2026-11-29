package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SingletonSet_removeAll_12_STest {

    @Test
    public void testRemoveAll() {
        // ----- scenario 1: collection contains the singleton element -----
        SingletonSet<String> set = new SingletonSet<>("alpha");
        assertEquals(1, set.size());
        assertTrue(set.contains("alpha"));

        Collection<String> collContaining = Arrays.asList("alpha", "beta");
        boolean changed = set.removeAll(collContaining);
        assertTrue("removeAll should report a change when the element is present", changed);
        assertTrue("Set should be empty after removal", set.isEmpty());
        assertEquals(0, set.size());

        // ----- scenario 2: collection does NOT contain the singleton element -----
        set = new SingletonSet<>("gamma");
        Collection<String> collNotContaining = Collections.singleton("delta");
        changed = set.removeAll(collNotContaining);
        assertFalse("removeAll should report no change when the element is absent", changed);
        assertEquals(1, set.size());
        assertTrue(set.contains("gamma"));

        // ----- scenario 3: null collection should throw NullPointerException -----
        try {
            set.removeAll(null);
            fail("removeAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
