package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SingletonList_toArray_5_SBTest {

    @Test
    public void testToArray() throws Exception {
        // Case 1: newly created list should be empty (element == UNINITIALIZED)
        SingletonList<Object> emptyList = new SingletonList<>();
        Object[] emptyArray = emptyList.toArray();
        assertNotNull("toArray must never return null", emptyArray);
        assertEquals("Empty list should produce an empty array", 0, emptyArray.length);

        // Case 2: after setting a concrete element, toArray should return a single‑element array
        SingletonList<Object> list = new SingletonList<>();
        Field elementField = SingletonList.class.getDeclaredField("element");
        elementField.setAccessible(true);
        String expected = "singleton element";
        elementField.set(list, expected);

        Object[] resultArray = list.toArray();
        assertNotNull("toArray must never return null", resultArray);
        assertEquals("List with one element should produce array of size 1", 1, resultArray.length);
        assertSame("Array element should be the same object stored in the list", expected, resultArray[0]);
    }
}
