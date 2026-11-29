package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Arrays;

/**
 * Tests for {@link SingletonList#equals(Object)}.
 */
public class SingletonList_equals_24_STest {

    @Test
    public void testEquals() {
        // Create a SingletonList containing the string "alpha"
        SingletonList<String> singleton = new SingletonList<>("alpha");

        // Reflexivity: an object must be equal to itself
        assertTrue("SingletonList should be equal to itself", singleton.equals(singleton));

        // Symmetry with another SingletonList having the same element
        SingletonList<String> sameSingleton = new SingletonList<>("alpha");
        assertTrue("Two SingletonLists with the same element should be equal", singleton.equals(sameSingleton));
        assertTrue("Equality must be symmetric", sameSingleton.equals(singleton));

        // Equality with a standard List that contains the same single element
        assertTrue("SingletonList should be equal to a List with the same single element",
                singleton.equals(Collections.singletonList("alpha")));
        assertTrue("Equality must be symmetric with a standard List",
                Collections.singletonList("alpha").equals(singleton));

        // Inequality when the other SingletonList has a different element
        SingletonList<String> differentSingleton = new SingletonList<>("beta");
        assertFalse("SingletonLists with different elements must not be equal",
                singleton.equals(differentSingleton));

        // Inequality when compared to a List with a different size
        assertFalse("SingletonList must not be equal to a List with more than one element",
                singleton.equals(Arrays.asList("alpha", "beta")));

        // Inequality when compared to null
        assertFalse("SingletonList must not be equal to null", singleton.equals(null));

        // Inequality when compared to an object of a completely different type
        assertFalse("SingletonList must not be equal to an object of a different class",
                singleton.equals("alpha"));
    }
}
