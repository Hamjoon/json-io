package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_toArray_5_SBTest {

    @Test
    public void testToArray() {
        // Test the empty (uninitialized) case
        SingletonSet emptySet = new SingletonSet(); // element == UNINITIALIZED
        Object[] emptyArray = emptySet.toArray();
        assertNotNull("Resulting array should not be null", emptyArray);
        assertEquals("Empty set should produce an array of length 0", 0, emptyArray.length);

        // Test the populated case
        String element = "singleton-element";
        SingletonSet populatedSet = new SingletonSet(element);
        Object[] populatedArray = populatedSet.toArray();
        assertNotNull("Resulting array should not be null", populatedArray);
        assertEquals("Populated set should produce an array of length 1", 1, populatedArray.length);
        assertEquals("Array element should be the original element", element, populatedArray[0]);

        // Ensure a new array instance is returned each call
        Object[] secondCallArray = populatedSet.toArray();
        assertNotSame("Each call to toArray should return a new array instance", populatedArray, secondCallArray);
        assertArrayEquals("Both arrays should contain the same element", populatedArray, secondCallArray);
    }
}
