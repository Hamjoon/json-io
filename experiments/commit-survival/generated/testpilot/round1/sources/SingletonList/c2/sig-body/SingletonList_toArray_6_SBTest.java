package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Arrays;

public class SingletonList_toArray_6_SBTest {

    @Test
    public void testToArray() throws Exception {
        // Create a fresh SingletonList instance (uses the default constructor)
        SingletonList<?> list = new SingletonList<>();

        // Access private fields via reflection
        Field elementField = SingletonList.class.getDeclaredField("element");
        elementField.setAccessible(true);
        Field uninitField = SingletonList.class.getDeclaredField("UNINITIALIZED");
        uninitField.setAccessible(true);
        Object UNINITIALIZED = uninitField.get(null);

        // -----------------------------------------------------------------
        // 1. element == UNINITIALIZED, supplied array length > 0
        // -----------------------------------------------------------------
        String[] supplied = new String[] { "first", "second" };
        Object returned = list.toArray(supplied);
        // same array instance should be returned
        assertSame("Returned array should be the same instance when element is UNINITIALIZED and array length > 0",
                supplied, returned);
        // first slot must be null, second slot unchanged
        assertNull("First element must be null when list is empty", supplied[0]);
        assertEquals("Second element must remain unchanged", "second", supplied[1]);

        // -----------------------------------------------------------------
        // 2. element == UNINITIALIZED, supplied array length == 0
        // -----------------------------------------------------------------
        String[] empty = new String[0];
        returned = list.toArray(empty);
        assertSame("Returned array should be the same empty array when element is UNINITIALIZED", empty, returned);
        assertEquals("Returned array should still be empty", 0, ((String[]) returned).length);

        // -----------------------------------------------------------------
        // 3. element is set, supplied array length > 0
        // -----------------------------------------------------------------
        // set the internal element to a concrete value
        elementField.set(list, "hello");
        String[] supplied2 = new String[] { "a", "b", "c" };
        returned = list.toArray(supplied2);
        assertSame("Returned array should be the same instance when element is present and array length > 0",
                supplied2, returned);
        assertEquals("First slot must contain the element", "hello", supplied2[0]);
        assertNull("Second slot must be null when array length > 1", supplied2[1]);
        // third slot should stay untouched
        assertEquals("Third slot must remain unchanged", "c", supplied2[2]);

        // -----------------------------------------------------------------
        // 4. element is set, supplied array length == 0
        // -----------------------------------------------------------------
        String[] empty2 = new String[0];
        returned = list.toArray(empty2);
        assertNotSame("A new array must be allocated when supplied array length is 0", empty2, returned);
        String[] resultArray = (String[]) returned;
        assertEquals("Resulting array must have length 1", 1, resultArray.length);
        assertEquals("The sole element must be the stored element", "hello", resultArray[0]);

        // -----------------------------------------------------------------
        // Verify that the internal state of the list has not been altered
        // -----------------------------------------------------------------
        assertSame("Internal element should still be the same object", "hello", elementField.get(list));
        assertNotSame("Internal element must not be the UNINITIALIZED sentinel", UNINITIALIZED, elementField.get(list));
    }
}
