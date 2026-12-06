package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SingletonList_toArray_5_SBTest {

    @Test
    public void testToArray() throws Exception {
        // Create a fresh SingletonList – it should be in the UNINITIALIZED state.
        SingletonList list = new SingletonList();

        // When uninitialized, toArray() must return an empty array.
        Object[] empty = list.toArray();
        assertEquals("Array should be empty when element is UNINITIALIZED", 0, empty.length);

        // Use reflection to inject a concrete element into the list.
        Field elementField = SingletonList.class.getDeclaredField("element");
        elementField.setAccessible(true);
        String expected = "test-element";
        elementField.set(list, expected);

        // Now toArray() must return a single‑element array containing the injected value.
        Object[] result = list.toArray();
        assertEquals("Array should contain exactly one element after setting element", 1, result.length);
        assertSame("The array element should be the same object that was set", expected, result[0]);
    }
}
