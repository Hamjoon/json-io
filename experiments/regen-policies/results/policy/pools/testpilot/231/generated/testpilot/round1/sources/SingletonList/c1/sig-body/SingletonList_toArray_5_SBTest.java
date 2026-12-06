package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SingletonList_toArray_5_SBTest {

    @Test
    public void testToArray() throws Exception {
        // Case 1: the list is uninitialized – toArray should return an empty array
        SingletonList emptyList = new SingletonList(); // default ctor leaves element UNINITIALIZED
        Object[] emptyResult = emptyList.toArray();
        assertNotNull("Result should never be null", emptyResult);
        assertEquals("Uninitialized list should produce an empty array", 0, emptyResult.length);

        // Case 2: the list holds a concrete element – toArray should return a single‑element array
        SingletonList populatedList = new SingletonList(); // start with default instance
        // Use reflection to inject a non‑UNINITIALIZED element
        Field elementField = SingletonList.class.getDeclaredField("element");
        elementField.setAccessible(true);
        String expected = "singleton element";
        elementField.set(populatedList, expected);

        Object[] populatedResult = populatedList.toArray();
        assertNotNull("Result should never be null", populatedResult);
        assertEquals("Populated list should produce an array of size 1", 1, populatedResult.length);
        assertEquals("Array element should be the injected value", expected, populatedResult[0]);
    }
}
