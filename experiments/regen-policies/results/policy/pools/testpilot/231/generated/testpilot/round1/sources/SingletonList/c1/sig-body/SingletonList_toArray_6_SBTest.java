package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_toArray_6_SBTest {

    @Test
    public void testToArray() {
        // ---------- Case 1: element present, array length >= 1 ----------
        SingletonList<String> listWithElement = new SingletonList<>("hello");
        String[] targetArray = new String[2]; // larger than needed
        String[] returnedArray = listWithElement.toArray(targetArray);

        // Should return the same array instance
        assertSame("Returned array should be the same instance when size >= 1", targetArray, returnedArray);
        // First element must be the stored element
        assertEquals("First element should be the stored value", "hello", returnedArray[0]);
        // The next slot must be cleared to null
        assertNull("Second element should be null", returnedArray[1]);

        // ---------- Case 2: element present, array length == 0 ----------
        String[] emptyTarget = new String[0];
        String[] newArray = listWithElement.toArray(emptyTarget);

        // Should create a new array (different instance) of size 1
        assertNotSame("A new array should be created when the supplied array is empty", emptyTarget, newArray);
        assertEquals("New array should have length 1", 1, newArray.length);
        assertEquals("New array's sole element should be the stored value", "hello", newArray[0]);

        // ---------- Case 3: no element (UNINITIALIZED), array length > 0 ----------
        SingletonList<Object> emptyList = new SingletonList<>();
        Object[] targetArray2 = new Object[3];
        Object[] returnedArray2 = emptyList.toArray(targetArray2);

        // Should return the same array instance
        assertSame("Returned array should be the same instance when list is empty and size > 0", targetArray2, returnedArray2);
        // First slot must be set to null
        assertNull("First element should be null for an uninitialized list", returnedArray2[0]);

        // ---------- Case 4: no element (UNINITIALIZED), array length == 0 ----------
        Object[] emptyTarget2 = new Object[0];
        Object[] returnedArray3 = emptyList.toArray(emptyTarget2);

        // Should return the same empty array (no new allocation)
        assertSame("Returned array should be the same empty instance when list is empty and supplied array is empty", emptyTarget2, returnedArray3);
        assertEquals("Returned array should still be empty", 0, returnedArray3.length);
    }
}
