package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_add_7_STest {

    @Test
    public void testAdd() {
        // Create an empty SingletonSet
        SingletonSet<String> set = new SingletonSet<>();

        // First add should succeed
        boolean firstAdd = set.add("first");
        assertTrue("Adding to an empty set should return true", firstAdd);
        assertEquals("Set should contain exactly one element after first add", 1, set.size());
        assertTrue("Set should contain the element that was added", set.contains("first"));

        // Adding the same element again should not change the set
        boolean secondAdd = set.add("first");
        assertFalse("Adding a duplicate element should return false", secondAdd);
        assertEquals("Set size should remain 1 after adding duplicate", 1, set.size());
        assertTrue("Set should still contain the original element", set.contains("first"));

        // Adding a different element – the contract of SingletonSet is that it can hold only one element.
        // Some implementations throw an exception, others simply return false.
        try {
            boolean thirdAdd = set.add("second");
            // If no exception is thrown, the method should return false and leave the set unchanged.
            assertFalse("Adding a different element should return false", thirdAdd);
            assertEquals("Set size should still be 1 after attempting to add a different element", 1, set.size());
            assertTrue("Set should still contain the original element", set.contains("first"));
        } catch (IllegalStateException | IllegalArgumentException e) {
            // Expected exception – verify that the set is unchanged.
            assertEquals("Set size should remain 1 after exception", 1, set.size());
            assertTrue("Set should still contain the original element after exception", set.contains("first"));
        }
    }
}
