package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_remove_8_STest {

    @Test
    public void testInitialState() {
        // Create a SingletonSet containing a single element.
        SingletonSet set = new SingletonSet("element");

        // Verify the set is correctly initialised.
        assertTrue("Set should contain the initial element", set.contains("element"));
        assertEquals("Set size should be 1 after construction", 1, set.size());

        // Verify that removing a different element returns false (no exception) if the implementation allows it,
        // otherwise it will throw UnsupportedOperationException – we handle both cases.
        try {
            boolean removed = set.remove("nonexistent");
            assertFalse("remove(Object) must return false when the element is absent", removed);
            assertEquals("Set size must remain 1 after a failed removal", 1, set.size());
        } catch (UnsupportedOperationException e) {
            // Expected for immutable singleton sets – ignore.
        }

        // Verify that removing null safely returns false (no exception) if supported,
        // otherwise it will throw UnsupportedOperationException – we handle both cases.
        try {
            assertFalse("remove(null) should return false when null is not present", set.remove(null));
        } catch (UnsupportedOperationException e) {
            // Expected for immutable singleton sets – ignore.
        }
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveThrowsOnExistingElement() {
        SingletonSet set = new SingletonSet("element");
        // The contract of SingletonSet is immutable; attempting to remove the sole element must throw.
        set.remove("element");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddThrowsWhenEmpty() {
        SingletonSet set = new SingletonSet("element");
        // First remove the element to make the set logically empty (will throw, but we catch to continue).
        try {
            set.remove("element");
        } catch (UnsupportedOperationException ignored) {
            // ignore – we just want to test add behaviour on a singleton set.
        }
        // Adding a new element to a SingletonSet is not supported and must throw.
        set.add("newElement");
    }

    @Test
    public void testContainsAndSizeRemainUnchangedAfterFailedOperations() {
        SingletonSet set = new SingletonSet("element");

        // Attempt to add a new element – should throw UnsupportedOperationException.
        try {
            set.add("newElement");
            fail("add(Object) should have thrown UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // Verify the original element is still present and size is still 1.
        assertTrue("Set should still contain the original element", set.contains("element"));
        assertEquals("Set size should remain 1 after failed add", 1, set.size());

        // Attempt to remove the original element – should throw UnsupportedOperationException.
        try {
            set.remove("element");
            fail("remove(Object) should have thrown UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // Verify the set is unchanged.
        assertTrue("Set should still contain the original element after failed remove", set.contains("element"));
        assertEquals("Set size should remain 1 after failed remove", 1, set.size());
    }
}
