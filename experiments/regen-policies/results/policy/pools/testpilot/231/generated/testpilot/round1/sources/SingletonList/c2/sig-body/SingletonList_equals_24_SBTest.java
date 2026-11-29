package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SingletonList_equals_24_SBTest {

    @Test
    public void testEquals() {
        // same instance
        SingletonList<String> s1 = new SingletonList<>("alpha");
        assertTrue("SingletonList should be equal to itself", s1.equals(s1));

        // equal to another List with the same single element
        List<String> javaSingleton = Collections.singletonList("alpha");
        assertTrue("SingletonList should be equal to a standard singleton list with same element", s1.equals(javaSingleton));
        assertTrue("Standard singleton list should be equal to SingletonList with same element", javaSingleton.equals(s1));

        // not equal to a List with a different element
        List<String> differentSingleton = Collections.singletonList("beta");
        assertFalse("SingletonList should not be equal to a singleton list with a different element", s1.equals(differentSingleton));

        // not equal to a List with more than one element
        List<String> largerList = Arrays.asList("alpha", "beta");
        assertFalse("SingletonList should not be equal to a list with a different size", s1.equals(largerList));

        // not equal to a non‑List object
        Object notAList = "alpha";
        assertFalse("SingletonList should not be equal to an object that is not a List", s1.equals(notAList));

        // not equal to null
        assertFalse("SingletonList should not be equal to null", s1.equals(null));

        // equal to another SingletonList with the same element
        SingletonList<String> s2 = new SingletonList<>("alpha");
        assertTrue("Two SingletonList instances with the same element should be equal", s1.equals(s2));
        assertTrue("Equality should be symmetric", s2.equals(s1));

        // not equal to another SingletonList with a different element
        SingletonList<String> s3 = new SingletonList<>("gamma");
        assertFalse("Two SingletonList instances with different elements should not be equal", s1.equals(s3));
    }
}
