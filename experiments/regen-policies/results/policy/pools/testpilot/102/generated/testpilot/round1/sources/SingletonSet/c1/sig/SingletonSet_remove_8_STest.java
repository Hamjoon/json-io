package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_remove_8_STest {

    @Test
    public void testRemove() {
        // Create a SingletonSet containing a single element.
        SingletonSet set = new SingletonSet("element");

        // Verify the set is correctly initialised.
        assertTrue("Set should contain the initial element", set.contains("element"));
        assertEquals("Set size should be 1 after construction", 1, set.size());

        // Remove the existing element – should succeed.
        boolean removed = set.remove("element");
        assertTrue("remove(Object) must return true when the element is present", removed);
        assertFalse("Set must no longer contain the element after removal", set.contains("element"));
        assertEquals("Set size must be 0 after successful removal", 0, set.size());

        // Attempt to remove a non‑existent element – must fail and leave the set unchanged.
        boolean notRemoved = set.remove("nonexistent");
        assertFalse("remove(Object) must return false when the element is absent", notRemoved);
        assertEquals("Set size must remain 0 after a failed removal", 0, set.size());

        // Verify that the set can accept a new element after being emptied.
        boolean added = set.add("newElement");
        assertTrue("add(Object) should succeed after the set has been emptied", added);
        assertTrue("Set should contain the newly added element", set.contains("newElement"));
        assertEquals("Set size should be 1 after adding a new element", 1, set.size());

        // Removing null should safely return false (no exception).
        assertFalse("remove(null) should return false when null is not present", set.remove(null));
    }
}
