package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_add_7_STest {

    /**
     * Verify that attempting to add an element to a {@link SingletonSet}
     * results in an {@link UnsupportedOperationException}. The set is
     * immutable with respect to addition.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testAddThrowsException() {
        SingletonSet<String> set = new SingletonSet<>();
        // This call must throw UnsupportedOperationException
        set.add("first");
    }

    /**
     * Ensure that a newly created empty {@link SingletonSet} reports the
     * correct size and does not contain any elements.
     */
    @Test
    public void testEmptySetBehavior() {
        SingletonSet<String> set = new SingletonSet<>();
        assertEquals("Empty set should have size 0", 0, set.size());
        assertFalse("Empty set should not contain any element", set.contains("anything"));
    }

    /**
     * Verify that a {@link SingletonSet} created with an initial element
     * correctly reports containment and size, and that attempts to add
     * another element still throw {@link UnsupportedOperationException}.
     */
    @Test
    public void testSingletonWithInitialElement() {
        SingletonSet<String> set = new SingletonSet<>("initial");
        assertEquals("Singleton set should have size 1", 1, set.size());
        assertTrue("Set should contain the initial element", set.contains("initial"));
        assertFalse("Set should not contain a different element", set.contains("other"));

        try {
            set.add("other");
            fail("Adding a second element should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // The original element must still be present after the failed add attempt
        assertTrue("Set should still contain the initial element", set.contains("initial"));
        assertEquals("Set size should remain 1", 1, set.size());
    }
}
