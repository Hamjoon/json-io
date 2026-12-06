package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collection;

public class SingletonSet_removeAll_12_STest {

    @Test
    public void testRemoveAll() {
        // Scenario 1: collection contains the singleton element -> should be removed
        SingletonSet<String> set1 = new SingletonSet<>("alpha");
        Collection<String> containsAlpha = Arrays.asList("alpha", "beta");
        boolean changed1 = set1.removeAll(containsAlpha);
        assertTrue("removeAll should return true when the element is removed", changed1);
        assertTrue("Set should be empty after removal", set1.isEmpty());
        assertEquals("Size should be 0 after removal", 0, set1.size());

        // Scenario 2: collection does NOT contain the singleton element -> no change
        SingletonSet<String> set2 = new SingletonSet<>("gamma");
        Collection<String> doesNotContainGamma = Arrays.asList("delta", "epsilon");
        boolean changed2 = set2.removeAll(doesNotContainGamma);
        assertFalse("removeAll should return false when nothing is removed", changed2);
        assertFalse("Set should not be empty when element is not removed", set2.isEmpty());
        assertEquals("Size should remain 1 when nothing is removed", 1, set2.size());
        assertTrue("Set should still contain the original element", set2.contains("gamma"));
    }
}
