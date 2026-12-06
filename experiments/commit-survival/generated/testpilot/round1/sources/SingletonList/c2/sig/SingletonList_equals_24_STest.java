package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SingletonList_equals_24_STest {

    @Test
    public void testEquals() {
        // Same element, same type
        SingletonList<String> listA1 = new SingletonList<>("alpha");
        SingletonList<String> listA2 = new SingletonList<>("alpha");
        // Different element
        SingletonList<String> listB = new SingletonList<>("beta");

        // Equality with another SingletonList having the same element
        assertTrue("SingletonList should be equal to another SingletonList with same element",
                listA1.equals(listA2));
        // Symmetry
        assertTrue(listA2.equals(listA1));

        // Inequality with another SingletonList having a different element
        assertFalse("SingletonList should not be equal to another SingletonList with different element",
                listA1.equals(listB));

        // Equality with a standard java.util.Collections.singletonList
        List<String> javaSingleton = Collections.singletonList("alpha");
        assertTrue("SingletonList should be equal to java.util.Collections.singletonList with same element",
                listA1.equals(javaSingleton));
        // The standard list's equals should also consider our SingletonList equal
        assertTrue("java.util.Collections.singletonList should be equal to SingletonList with same element",
                javaSingleton.equals(listA1));

        // Equality with an ArrayList containing the same single element
        List<String> arrayList = new ArrayList<>();
        arrayList.add("alpha");
        assertTrue("SingletonList should be equal to an ArrayList containing the same single element",
                listA1.equals(arrayList));
        // And vice‑versa
        assertTrue("ArrayList containing a single element should be equal to SingletonList",
                arrayList.equals(listA1));

        // Inequality with a list of different size (>1)
        List<String> multiList = Arrays.asList("alpha", "beta");
        assertFalse("SingletonList should not be equal to a list with more than one element",
                listA1.equals(multiList));

        // Inequality with null
        assertFalse("SingletonList should not be equal to null", listA1.equals(null));

        // Inequality with an object of unrelated type
        assertFalse("SingletonList should not be equal to an object of a different class",
                listA1.equals("alpha"));
    }
}
