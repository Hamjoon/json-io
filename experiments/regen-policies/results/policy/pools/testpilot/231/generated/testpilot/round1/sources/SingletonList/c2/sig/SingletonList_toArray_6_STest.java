package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SingletonList_toArray_6_STest {

    @Test
    public void testToArray() {
        // Create a SingletonList containing a single element.
        SingletonList<String> list = new SingletonList<>("hello");

        // Scenario 1: supplied array is smaller than the list size (length 0).
        String[] smallArray = new String[0];
        String[] resultFromSmall = list.toArray(smallArray);

        // A new array should be created, its length must be 1 and contain the element.
        assertNotSame("A new array should be allocated when the supplied array is too small",
                smallArray, resultFromSmall);
        assertEquals("Resulting array should have length 1", 1, resultFromSmall.length);
        assertEquals("The sole element should be the list's element", "hello", resultFromSmall[0]);

        // Scenario 2: supplied array is larger than the list size (length 2).
        String[] largeArray = new String[2];
        String[] resultFromLarge = list.toArray(largeArray);

        // The supplied array should be returned unchanged.
        assertSame("When the supplied array is large enough, it should be returned",
                largeArray, resultFromLarge);
        // First slot must contain the element, second slot must be set to null.
        assertEquals("First element should be the list's element", "hello", resultFromLarge[0]);
        assertThat("Remaining slot should be null", resultFromLarge[1], Matchers.nullValue());
    }
}
