package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class SingletonSet_toArray_5_SBTest {

    @Test
    public void testToArray() throws Exception {
        // ----- Scenario 1: SingletonSet contains a real element -----
        SingletonSet<String> setWithElement = new SingletonSet<>("hello");
        Object[] resultWithElement = setWithElement.toArray();

        // Verify that the array has exactly one entry and that entry is the element we supplied.
        assertEquals("Array length should be 1 when element is present", 1, resultWithElement.length);
        assertEquals("Array element should match the stored element", "hello", resultWithElement[0]);

        // ----- Scenario 2: SingletonSet is in the UNINITIALIZED state -----
        // Create an instance using the no‑arg constructor (which leaves it UNINITIALIZED).
        SingletonSet<Object> uninitializedSet = new SingletonSet<>();

        // Use reflection to obtain the private static sentinel UNINITIALIZED and the private field 'element'.
        Field uninitializedField = SingletonSet.class.getDeclaredField("UNINITIALIZED");
        uninitializedField.setAccessible(true);
        Object UNINITIALIZED = uninitializedField.get(null);

        Field elementField = SingletonSet.class.getDeclaredField("element");
        elementField.setAccessible(true);
        // Explicitly set the element to the sentinel to guarantee the state (in case the constructor already did it).
        elementField.set(uninitializedSet, UNINITIALIZED);

        Object[] resultUninitialized = uninitializedSet.toArray();

        // Verify that the array is empty when the set is UNINITIALIZED.
        assertEquals("Array length should be 0 when element is UNINITIALIZED", 0, resultUninitialized.length);
    }
}
