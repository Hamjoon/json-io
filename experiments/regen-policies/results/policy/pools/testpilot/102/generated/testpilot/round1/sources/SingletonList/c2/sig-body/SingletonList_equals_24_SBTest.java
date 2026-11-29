package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SingletonList_equals_24_SBTest {

    @Test
    public void testEquals() {
        // Create a SingletonList with a single element "a"
        SingletonList<String> singleton = new SingletonList<>("a");

        // 1. Reflexive: same instance should be equal
        assertTrue("SingletonList should be equal to itself", singleton.equals(singleton));

        // 2. Equal to another List with the same single element
        List<String> javaSingleton = Collections.singletonList("a");
        assertTrue("SingletonList should be equal to java.util.Collections.singletonList with same element",
                singleton.equals(javaSingleton));

        // 3. Not equal to a List with a different element
        List<String> differentElement = Collections.singletonList("b");
        assertFalse("SingletonList should not be equal to a list with a different element",
                singleton.equals(differentElement));

        // 4. Not equal to an empty list
        List<String> empty = Collections.emptyList();
        assertFalse("SingletonList should not be equal to an empty list",
                singleton.equals(empty));

        // 5. Not equal to a larger list
        List<String> larger = Arrays.asList("a", "b");
        assertFalse("SingletonList should not be equal to a list with more than one element",
                singleton.equals(larger));

        // 6. Not equal to an object that is not a List
        String notAList = "not a list";
        assertFalse("SingletonList should not be equal to a non‑List object",
                singleton.equals(notAList));

        // 7. Not equal to null
        assertFalse("SingletonList should not be equal to null",
                singleton.equals(null));
    }
}
