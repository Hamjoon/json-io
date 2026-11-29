package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Collections;
import java.util.Arrays;

public class SingletonSet_removeAll_12_STest {

    @Test
    public void testRemoveAll() {
        // Case 1: collection contains the sole element -> should remove and return true
        SingletonSet<String> set1 = new SingletonSet<>("alpha");
        Collection<String> coll1 = Collections.singleton("alpha");
        boolean changed1 = set1.removeAll(coll1);
        assertTrue("removeAll should return true when element is removed", changed1);
        assertTrue("Set should be empty after removal", set1.isEmpty());

        // Case 2: collection does NOT contain the sole element -> should not remove and return false
        SingletonSet<String> set2 = new SingletonSet<>("beta");
        Collection<String> coll2 = Collections.singleton("gamma");
        boolean changed2 = set2.removeAll(coll2);
        assertFalse("removeAll should return false when nothing is removed", changed2);
        assertEquals("Set should still contain its element", 1, set2.size());
        assertTrue("Set should still contain the original element", set2.contains("beta"));

        // Case 3: collection contains the element among other elements -> should remove and return true
        SingletonSet<String> set3 = new SingletonSet<>("delta");
        Collection<String> coll3 = Arrays.asList("delta", "epsilon", "zeta");
        boolean changed3 = set3.removeAll(coll3);
        assertTrue("removeAll should return true when element is removed from a larger collection", changed3);
        assertTrue("Set should be empty after removal", set3.isEmpty());
    }
}
