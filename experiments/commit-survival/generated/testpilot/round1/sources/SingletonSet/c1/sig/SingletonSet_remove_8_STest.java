package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_remove_8_STest {

    @Test
    public void testRemove() {
        // --- Scenario 1: remove the only element present ---
        SingletonSet<String> set = new SingletonSet<>("alpha");
        // pre‑condition: the set contains the element
        assertTrue("Set should contain the element before removal", set.contains("alpha"));
        // remove the element
        assertTrue("remove(Object) must return true when the element is present", set.remove("alpha"));
        // post‑condition: the set is now empty
        assertFalse("Set should no longer contain the removed element", set.contains("alpha"));
        assertTrue("Set should be empty after removal", set.isEmpty());

        // --- Scenario 2: attempt to remove a non‑present element ---
        SingletonSet<Integer> intSet = new SingletonSet<>(123);
        // pre‑condition: the set contains its sole element
        assertTrue(intSet.contains(123));
        // removal of a different value must fail and return false
        assertFalse("remove(Object) must return false when the element is not present", intSet.remove(999));
        // the original element must still be present
        assertTrue("Original element must remain after failed removal", intSet.contains(123));

        // --- Scenario 3: remove null when the stored element is null ---
        SingletonSet<Object> nullSet = new SingletonSet<>(null);
        assertTrue(nullSet.contains(null));
        assertTrue("remove(null) must succeed when the stored element is null", nullSet.remove(null));
        assertFalse(nullSet.contains(null));
        assertTrue(nullSet.isEmpty());
    }
}
