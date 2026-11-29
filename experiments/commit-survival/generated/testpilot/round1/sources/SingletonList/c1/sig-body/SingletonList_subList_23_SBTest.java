package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

public class SingletonList_subList_23_SBTest {

    @Test
    public void testSubList() {
        // Create a SingletonList with a known element
        SingletonList<String> singleton = new SingletonList<>("element");

        // subList(0,1) should return a list containing the single element
        List<String> full = singleton.subList(0, 1);
        assertEquals("subList(0,1) should contain exactly one element", 1, full.size());
        assertEquals("The element returned by subList should match the original", "element", full.get(0));

        // subList(0,0) should return an empty list
        List<String> empty = singleton.subList(0, 0);
        assertTrue("subList(0,0) should be empty", empty.isEmpty());

        // Any other range should throw IndexOutOfBoundsException
        try {
            singleton.subList(1, 1);
            fail("subList with fromIndex != 0 should throw IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        try {
            singleton.subList(0, 2);
            fail("subList with toIndex != 1 should throw IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        try {
            singleton.subList(-1, 0);
            fail("subList with negative fromIndex should throw IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
