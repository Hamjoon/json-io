package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link SingletonList#equals(Object)}.
 */
public class SingletonList_equals_24_STest {

    @Test
    public void testEquals() {
        // Create SingletonList instances
        SingletonList<String> listA = new SingletonList<>("alpha");
        SingletonList<String> listB = new SingletonList<>("alpha");
        SingletonList<String> listC = new SingletonList<>("beta");

        // Create regular Java Lists for cross‑type comparison
        List<String> javaListSame = Collections.singletonList("alpha");
        List<String> javaListDiff = Collections.singletonList("beta");

        // Reflexive
        assertTrue("SingletonList should be equal to itself", listA.equals(listA));

        // Symmetric with another SingletonList having the same element
        assertTrue("Two SingletonLists with equal elements should be equal", listA.equals(listB));
        assertTrue("Symmetry check", listB.equals(listA));

        // Different element
        assertFalse("SingletonLists with different elements should not be equal", listA.equals(listC));

        // Comparison with a regular List containing the same single element
        assertTrue("SingletonList should be equal to a regular List with the same single element", listA.equals(javaListSame));
        assertTrue("Regular List should be equal to a SingletonList with the same element", javaListSame.equals(listA));

        // Comparison with a regular List containing a different element
        assertFalse("SingletonList should not be equal to a List with a different element", listA.equals(javaListDiff));

        // Null comparison
        assertFalse("SingletonList should not be equal to null", listA.equals(null));

        // Different type comparison
        assertFalse("SingletonList should not be equal to an object of unrelated type", listA.equals("alpha"));
    }
}
