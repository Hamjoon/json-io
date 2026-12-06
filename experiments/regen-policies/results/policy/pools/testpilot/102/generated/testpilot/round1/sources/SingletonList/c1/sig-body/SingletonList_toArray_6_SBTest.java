package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Arrays;

public class SingletonList_toArray_6_SBTest {

    @Test
    public void testToArray() throws Exception {
        // Obtain reflective access to the private fields of SingletonList
        Class<?> clazz = SingletonList.class;
        Field elementField = clazz.getDeclaredField("element");
        elementField.setAccessible(true);
        Field uninitializedField = clazz.getDeclaredField("UNINITIALIZED");
        uninitializedField.setAccessible(true);
        Object UNINITIALIZED = uninitializedField.get(null); // static field

        // -----------------------------------------------------------------
        // 1. element == UNINITIALIZED, array length > 0
        // -----------------------------------------------------------------
        SingletonList list = new SingletonList();               // default ctor
        elementField.set(list, UNINITIALIZED);                  // simulate empty list
        String[] target1 = new String[]{"placeholder", "second"};
        String[] result1 = list.toArray(target1);
        // The same array instance must be returned
        assertSame("Result array should be the same instance when length > 0", target1, result1);
        // First element must be set to null, second element unchanged (but we don't care)
        assertNull("First element must be null when list is empty", result1[0]);

        // -----------------------------------------------------------------
        // 2. element is set, array length > 0 (and > 1)
        // -----------------------------------------------------------------
        elementField.set(list, "hello");
        String[] target2 = new String[2];
        String[] result2 = list.toArray(target2);
        assertSame("Result array should be the same instance when length > 0", target2, result2);
        assertEquals("First element must contain the stored value", "hello", result2[0]);
        assertNull("Second element must be null when array is larger than needed", result2[1]);

        // -----------------------------------------------------------------
        // 3. element is set, array length == 0 (new array must be created)
        // -----------------------------------------------------------------
        elementField.set(list, "world");
        String[] empty = new String[0];
        String[] result3 = list.toArray(empty);
        // A new array should be returned (different instance)
        assertNotSame("A new array must be created when supplied array length is 0", empty, result3);
        // New array must have length 1 and contain the element
        assertEquals("New array must have length 1", 1, result3.length);
        assertEquals("New array must contain the stored element", "world", result3[0]);

        // Additional sanity: ensure the original empty array is still empty
        assertEquals("Original empty array must remain empty", 0, empty.length);
    }
}
