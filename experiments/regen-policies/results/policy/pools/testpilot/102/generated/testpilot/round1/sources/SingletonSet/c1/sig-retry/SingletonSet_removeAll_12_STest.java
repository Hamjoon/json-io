package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collection;

public class SingletonSet_removeAll_12_STest {

    @Test
    public void testRemoveAllThrowsUnsupportedOperationException() {
        SingletonSet<String> set = new SingletonSet<>("alpha");
        Collection<String> collection = Arrays.asList("alpha", "beta");
        try {
            set.removeAll(collection);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            // expected – SingletonSet does not support removeAll
        }
    }

    @Test
    public void testSetRemainsUnchangedAfterFailedRemoveAll() {
        SingletonSet<String> set = new SingletonSet<>("gamma");
        Collection<String> collection = Arrays.asList("delta", "epsilon");
        try {
            set.removeAll(collection);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            // expected – SingletonSet does not support removeAll
        }

        // Verify that the set is still intact
        assertFalse("Set should not be empty", set.isEmpty());
        assertEquals("Size should remain 1", 1, set.size());
        assertTrue("Set should still contain the original element", set.contains("gamma"));
    }
}
