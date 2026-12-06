package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link SingletonList#equals(Object)}.
 */
public class SingletonList_equals_24_STest {

    @Test
    public void testEquals() {
        // a SingletonList containing a single element "a"
        SingletonList<String> singletonA = new SingletonList<>("a");

        // reflexive
        assertTrue("SingletonList should be equal to itself", singletonA.equals(singletonA));

        // symmetric with another SingletonList having the same element
        SingletonList<String> anotherSingletonA = new SingletonList<>("a");
        assertTrue("Two SingletonLists with the same element should be equal", singletonA.equals(anotherSingletonA));
        assertTrue("Symmetry: the other SingletonList should also be equal", anotherSingletonA.equals(singletonA));

        // not equal to a SingletonList with a different element
        SingletonList<String> singletonB = new SingletonList<>("b");
        assertFalse("SingletonList with different element must not be equal", singletonA.equals(singletonB));

        // equal to a regular List (e.g., ArrayList) that contains the same single element
        List<String> arrayListA = Arrays.asList("a");
        assertTrue("SingletonList should be equal to a List with the same single element", singletonA.equals(arrayListA));
        // and the reverse direction (List's equals should also consider it equal)
        assertTrue("List should be equal to SingletonList with the same single element", arrayListA.equals(singletonA));

        // not equal to a regular List with a different single element
        List<String> arrayListB = Arrays.asList("b");
        assertFalse("SingletonList must not be equal to a List with a different element", singletonA.equals(arrayListB));

        // not equal to a List with more than one element
        List<String> arrayListAB = Arrays.asList("a", "b");
        assertFalse("SingletonList must not be equal to a List with more than one element", singletonA.equals(arrayListAB));

        // not equal to null
        assertFalse("SingletonList must not be equal to null", singletonA.equals(null));

        // not equal to an object of a completely different type
        assertFalse("SingletonList must not be equal to an object of a different class", singletonA.equals("a"));
    }
}
