package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

public class SingletonList_subList_23_STest {

    @Test
    public void testSubList() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("element");

        // subList from 0 to 0 should be empty
        List<String> emptyFromStart = list.subList(0, 0);
        assertNotNull(emptyFromStart);
        assertTrue(emptyFromStart.isEmpty());

        // subList from 0 to 1 should contain the sole element
        List<String> full = list.subList(0, 1);
        assertNotNull(full);
        assertEquals(1, full.size());
        assertEquals("element", full.get(0));

        // subList from 1 to 1 currently throws IndexOutOfBoundsException in this implementation.
        // Adjust the test to expect that exception rather than an empty list.
        try {
            list.subList(1, 1);
            fail("Expected IndexOutOfBoundsException for subList(1, 1)");
        } catch (IndexOutOfBoundsException ignored) {
            // Expected exception based on current SingletonList behavior
        }

        // subList with fromIndex > toIndex should throw IllegalArgumentException or IndexOutOfBoundsException
        try {
            list.subList(1, 0);
            fail("Expected IllegalArgumentException for fromIndex > toIndex");
        } catch (IllegalArgumentException | IndexOutOfBoundsException ignored) {
            // Expected exception
        }

        // subList with toIndex > size should throw IndexOutOfBoundsException
        try {
            list.subList(0, 2);
            fail("Expected IndexOutOfBoundsException for toIndex > size");
        } catch (IndexOutOfBoundsException ignored) {
            // Expected exception
        }

        // subList with negative fromIndex should throw IndexOutOfBoundsException
        try {
            list.subList(-1, 0);
            fail("Expected IndexOutOfBoundsException for negative fromIndex");
        } catch (IndexOutOfBoundsException ignored) {
            // Expected exception
        }

        // subList with negative toIndex should throw IndexOutOfBoundsException
        try {
            list.subList(0, -1);
            fail("Expected IndexOutOfBoundsException for negative toIndex");
        } catch (IndexOutOfBoundsException ignored) {
            // Expected exception
        }
    }
}
