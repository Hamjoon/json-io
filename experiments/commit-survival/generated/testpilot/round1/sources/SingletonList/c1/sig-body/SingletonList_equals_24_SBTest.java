package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.Collections;
import java.util.ArrayList;

public class SingletonList_equals_24_SBTest {

    @Test
    public void testEquals() {
        // Create a SingletonList with a single element "a"
        SingletonList<String> singleton = new SingletonList<>("a");

        // Reflexive: object should be equal to itself
        assertTrue(singleton.equals(singleton));

        // Equal to another List implementation with the same single element
        List<String> javaSingleton = Collections.singletonList("a");
        assertTrue(singleton.equals(javaSingleton));

        // Equal to an ArrayList containing the same single element
        List<String> arrayList = new ArrayList<>();
        arrayList.add("a");
        assertTrue(singleton.equals(arrayList));

        // Not equal to a List with a different element
        List<String> differentElement = Collections.singletonList("b");
        assertFalse(singleton.equals(differentElement));

        // Not equal to an empty List
        List<String> emptyList = Collections.emptyList();
        assertFalse(singleton.equals(emptyList));

        // Not equal to a List with more than one element
        List<String> twoElements = new ArrayList<>();
        twoElements.add("a");
        twoElements.add("b");
        assertFalse(singleton.equals(twoElements));

        // Not equal to an object that is not a List
        assertFalse(singleton.equals("a"));

        // Not equal to null
        assertFalse(singleton.equals(null));
    }
}
