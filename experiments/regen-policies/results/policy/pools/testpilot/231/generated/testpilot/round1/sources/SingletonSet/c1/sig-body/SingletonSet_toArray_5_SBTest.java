package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SingletonSet_toArray_5_SBTest {

    @Test
    public void testToArray() throws Exception {
        // Create a SingletonSet instance (uses the default constructor)
        SingletonSet set = new SingletonSet();

        // Access the private 'element' field
        Field elementField = SingletonSet.class.getDeclaredField("element");
        elementField.setAccessible(true);

        // Access the private static 'UNINITIALIZED' sentinel
        Field uninitField = SingletonSet.class.getDeclaredField("UNINITIALIZED");
        uninitField.setAccessible(true);
        Object UNINITIALIZED = uninitField.get(null);

        // ---- Case 1: element is UNINITIALIZED -> should return an empty array ----
        elementField.set(set, UNINITIALIZED);
        Object[] emptyArray = set.toArray();
        assertNotNull("Resulting array should not be null", emptyArray);
        assertEquals("Array should be empty when element is UNINITIALIZED", 0, emptyArray.length);

        // ---- Case 2: element is a concrete value -> should return a single‑element array ----
        String testValue = "singleton";
        elementField.set(set, testValue);
        Object[] singletonArray = set.toArray();
        assertNotNull("Resulting array should not be null", singletonArray);
        assertEquals("Array should contain exactly one element", 1, singletonArray.length);
        assertSame("Array element should be the same object that was set", testValue, singletonArray[0]);
    }
}
