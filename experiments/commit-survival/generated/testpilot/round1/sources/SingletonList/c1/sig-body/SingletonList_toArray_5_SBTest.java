package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SingletonList_toArray_5_SBTest {

    @Test
    public void testToArray() throws Exception {
        // Create a fresh SingletonList instance (default state should be UNINITIALIZED)
        SingletonList list = new SingletonList();

        // Access the private static UNINITIALIZED sentinel
        Field uninitField = SingletonList.class.getDeclaredField("UNINITIALIZED");
        uninitField.setAccessible(true);
        Object UNINITIALIZED = uninitField.get(null);

        // Access the private 'element' field
        Field elementField = SingletonList.class.getDeclaredField("element");
        elementField.setAccessible(true);

        // ---- Scenario 1: element is UNINITIALIZED -> toArray() should return an empty array ----
        Object[] emptyArray = list.toArray();
        assertEquals("Array should be empty when element is UNINITIALIZED", 0, emptyArray.length);

        // ---- Scenario 2: element is set to a concrete value -> toArray() should return a single‑element array ----
        String testValue = "test-element";
        elementField.set(list, testValue);   // inject the test value directly

        Object[] singleArray = list.toArray();
        assertEquals("Array should contain exactly one element after setting element", 1, singleArray.length);
        assertSame("The array element should be the same object that was set", testValue, singleArray[0]);
    }
}
