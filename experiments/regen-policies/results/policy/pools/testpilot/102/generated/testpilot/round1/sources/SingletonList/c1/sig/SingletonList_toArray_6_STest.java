package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class SingletonList_toArray_6_STest {

    @Test
    public void testToArray() {
        // Create a SingletonList containing a single String element.
        SingletonList<String> list = new SingletonList<>("hello");

        // -------------------------------------------------
        // Scenario 1: supplied array is too small (length == 0)
        // -------------------------------------------------
        String[] tinyArray = new String[0];
        String[] resultFromTiny = list.toArray(tinyArray);

        // A new array must be allocated, it must contain the element,
        // and its length must be exactly 1.
        assertNotSame("A new array should be created when the supplied array is too small",
                tinyArray, resultFromTiny);
        assertEquals("Result array should have length 1", 1, resultFromTiny.length);
        assertEquals("The sole element should be the list's element", "hello", resultFromTiny[0]);

        // -------------------------------------------------
        // Scenario 2: supplied array is large enough (length >= 1)
        // -------------------------------------------------
        String[] bigArray = new String[2];
        bigArray[0] = "first";
        bigArray[1] = "second";

        String[] resultFromBig = list.toArray(bigArray);

        // The same array instance should be returned.
        assertSame("When the supplied array is large enough, the same array should be returned",
                bigArray, resultFromBig);

        // The first slot must contain the list element, the second must be set to null
        // as required by the List.toArray(T[]) contract.
        assertEquals("First element should be replaced with the list's element", "hello", resultFromBig[0]);
        assertNull("The element following the last list element must be set to null", resultFromBig[1]);

        // Verify that the returned array still matches the expected contents using Hamcrest.
        assertThat("Returned array should contain the expected values",
                resultFromBig, arrayContaining("hello", null));
    }
}
