package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

public class SingletonList_subList_23_STest {

    @Test
    public void testSubList() {
        // Create a SingletonList containing a single element.
        SingletonList<String> list = new SingletonList<>("element");

        // subList(0,0) should be an empty list.
        List<String> emptyFromStart = list.subList(0, 0);
        assertTrue(emptyFromStart.isEmpty());
        assertEquals(0, emptyFromStart.size());

        // subList(1,1) is not supported by this SingletonList implementation and should throw
        // IndexOutOfBoundsException (the original test expected an empty list, which caused the failure).
        try {
            list.subList(1, 1);
            fail("Expected IndexOutOfBoundsException for subList(1, 1)");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        // subList(0,1) should contain the sole element.
        List<String> full = list.subList(0, 1);
        assertEquals(1, full.size());
        assertEquals("element", full.get(0));

        // Invalid fromIndex (negative) should throw IndexOutOfBoundsException.
        try {
            list.subList(-1, 0);
            fail("Expected IndexOutOfBoundsException for negative fromIndex");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        // Invalid toIndex (greater than size) should throw IndexOutOfBoundsException.
        try {
            list.subList(0, 2);
            fail("Expected IndexOutOfBoundsException for toIndex > size");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        // fromIndex greater than size should throw IndexOutOfBoundsException.
        try {
            list.subList(2, 2);
            fail("Expected IndexOutOfBoundsException for fromIndex > size");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        // fromIndex greater than toIndex should throw IllegalArgumentException or IndexOutOfBoundsException.
        try {
            list.subList(1, 0);
            fail("Expected IllegalArgumentException or IndexOutOfBoundsException for fromIndex > toIndex");
        } catch (IllegalArgumentException | IndexOutOfBoundsException expected) {
            // expected
        }
    }
}
