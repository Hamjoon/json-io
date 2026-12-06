package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Arrays;

public class SingletonSet_toArray_6_SBTest {

    @Test
    public void testToArray() throws Exception {
        // Obtain reflective access to the private fields of SingletonSet
        Field elementField = SingletonSet.class.getDeclaredField("element");
        elementField.setAccessible(true);
        Field uninitField = SingletonSet.class.getDeclaredField("UNINITIALIZED");
        uninitField.setAccessible(true);
        Object UNINITIALIZED = uninitField.get(null);

        // -----------------------------------------------------------------
        // Scenario 1: element == UNINITIALIZED, array length > 0
        // -----------------------------------------------------------------
        SingletonSet<String> set1 = new SingletonSet<>();
        elementField.set(set1, UNINITIALIZED);               // simulate uninitialized state
        String[] preFilled = new String[] { "a", "b" };
        String[] result1 = set1.toArray(preFilled);
        // Should return the same array unchanged
        assertSame("Returned array should be the same instance when element is UNINITIALIZED",
                preFilled, result1);
        assertArrayEquals("Array contents must remain unchanged when element is UNINITIALIZED",
                new String[] { "a", "b" }, result1);

        // -----------------------------------------------------------------
        // Scenario 2: element is set, supplied array length > 1
        // -----------------------------------------------------------------
        SingletonSet<String> set2 = new SingletonSet<>();
        elementField.set(set2, "hello");
        String[] larger = new String[2];
        larger[0] = "x";
        larger[1] = "y";
        String[] result2 = set2.toArray(larger);
        // Should reuse the supplied array, set element at index 0 and null at index 1
        assertSame("Returned array should be the same instance when a suitable array is supplied",
                larger, result2);
        assertEquals("First element must be the singleton value", "hello", result2[0]);
        assertNull("Second element must be null when array length > 1", result2[1]);

        // -----------------------------------------------------------------
        // Scenario 3: element is set, supplied array length == 0
        // -----------------------------------------------------------------
        SingletonSet<String> set3 = new SingletonSet<>();
        elementField.set(set3, "world");
        String[] empty = new String[0];
        String[] result3 = set3.toArray(empty);
        // Should create a new array of length 1 containing the element
        assertNotSame("A new array must be created when supplied array length is 0", empty, result3);
        assertEquals("New array must have length 1", 1, result3.length);
        assertEquals("New array must contain the singleton element", "world", result3[0]);
    }
}
