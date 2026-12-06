package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_toArray_5_SBTest {

    @Test
    public void testToArray() {
        // Test the case where the SingletonSet contains an element
        SingletonSet<String> setWithElement = new SingletonSet<>("hello");
        Object[] arrayWithElement = setWithElement.toArray();
        assertNotNull("Array should not be null when element is present", arrayWithElement);
        assertEquals("Array length should be 1 when element is present", 1, arrayWithElement.length);
        assertEquals("Array should contain the original element", "hello", arrayWithElement[0]);

        // Test the case where the SingletonSet is empty (UNINITIALIZED)
        SingletonSet<Object> emptySet = new SingletonSet<>();
        Object[] emptyArray = emptySet.toArray();
        assertNotNull("Array should not be null when set is empty", emptyArray);
        assertEquals("Array length should be 0 when set is empty", 0, emptyArray.length);
    }
}
