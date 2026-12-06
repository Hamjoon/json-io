package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_remove_8_STest {

    @Test
    public void testRemoveUnsupportedOperation() {
        // --- Scenario 1: attempt to remove the only element present ---
        SingletonSet<String> set = new SingletonSet<>("alpha");
        // pre‑condition: the set contains the element
        assertTrue("Set should contain the element before removal", set.contains("alpha"));
        // removal must throw UnsupportedOperationException
        try {
            set.remove("alpha");
            fail("remove(Object) should throw UnsupportedOperationException for a singleton set");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
        // post‑condition: the set is unchanged
        assertTrue("Set should still contain the element after failed removal", set.contains("alpha"));
        assertFalse("Set should not be empty", set.isEmpty());

        // --- Scenario 2: attempt to remove a non‑present element ---
        SingletonSet<Integer> intSet = new SingletonSet<>(123);
        // pre‑condition: the set contains its sole element
        assertTrue(intSet.contains(123));
        // removal of a different value must also throw UnsupportedOperationException
        try {
            intSet.remove(999);
            fail("remove(Object) should throw UnsupportedOperationException for a singleton set");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
        // the original element must still be present
        assertTrue("Original element must remain after failed removal", intSet.contains(123));

        // --- Scenario 3: attempt to remove null when the stored element is null ---
        SingletonSet<Object> nullSet = new SingletonSet<>(null);
        assertTrue(nullSet.contains(null));
        try {
            nullSet.remove(null);
            fail("remove(null) should throw UnsupportedOperationException for a singleton set");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
        // the set should still be unchanged (still contains null)
        assertTrue(nullSet.contains(null));
        assertFalse("Set should not be empty", nullSet.isEmpty());
    }
}
