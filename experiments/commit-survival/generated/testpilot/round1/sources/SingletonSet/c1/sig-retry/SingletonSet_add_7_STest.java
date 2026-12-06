package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;

import static org.junit.Assert.*;

public class SingletonSet_add_7_STest {

    @Test
    public void testAddThrowsUnsupportedOperationException() {
        // The SingletonSet does not support mutation via add()
        SingletonSet<String> set = new SingletonSet<>();

        try {
            set.add("first");
            fail("Expected UnsupportedOperationException when adding to SingletonSet");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // Verify the set is still empty
        assertTrue("Set should still be empty after failed add", set.isEmpty());
        assertEquals("Size should be 0 after failed add", 0, set.size());
    }

    @Test
    public void testContainsAndSizeAfterConstruction() {
        // Construct a SingletonSet that already contains an element
        SingletonSet<String> set = new SingletonSet<>("first");

        assertTrue("Set should contain the element supplied to the constructor", set.contains("first"));
        assertEquals("Size should be 1 after construction with an element", 1, set.size());

        // Adding the same element again must still throw
        try {
            set.add("first");
            fail("Expected UnsupportedOperationException when adding to a non‑empty SingletonSet");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // Adding a different element must also throw
        try {
            set.add("second");
            fail("Expected UnsupportedOperationException when adding a different element");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // The original element must still be present
        assertTrue("Set should still contain the original element", set.contains("first"));
        assertFalse("Set should not contain a different element", set.contains("second"));
    }

    @Test
    public void testNullElementBehaviour() {
        // Construct a SingletonSet that holds null
        SingletonSet<Object> nullSet = new SingletonSet<>(null);

        assertTrue("Set should contain null after construction", nullSet.contains(null));
        assertEquals("Size should be 1 when constructed with null", 1, nullSet.size());

        // Any attempt to add (null or non‑null) must throw
        try {
            nullSet.add(null);
            fail("Expected UnsupportedOperationException when adding null to a SingletonSet that already holds null");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        try {
            nullSet.add("notNull");
            fail("Expected UnsupportedOperationException when adding a non‑null element to a SingletonSet that holds null");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // Verify the set still only contains null
        assertTrue("Set should still contain null", nullSet.contains(null));
        assertFalse("Set should not contain a non‑null element", nullSet.contains("notNull"));
        assertEquals("Size should remain 1", 1, nullSet.size());
    }
}
