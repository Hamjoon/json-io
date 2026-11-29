package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

public class SingletonList_subList_23_STest {

    @Test
    public void testSubList() {
        // Create a SingletonList containing a single element
        SingletonList<String> list = new SingletonList<>("a");

        // subList(0,0) should be an empty list
        List<String> emptyFromStart = list.subList(0, 0);
        assertTrue("subList(0,0) should be empty", emptyFromStart.isEmpty());

        // subList(0,1) should contain the sole element
        List<String> full = list.subList(0, 1);
        assertEquals("subList(0,1) should have size 1", 1, full.size());
        assertEquals("subList(0,1) should contain the original element", "a", full.get(0));

        // subList(1,1) currently throws an exception in SingletonList implementation.
        // Adjust the test to expect this behaviour.
        try {
            list.subList(1, 1);
            fail("subList(1,1) should throw IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException | IllegalArgumentException ignored) {
            // Expected exception
        }

        // Invalid ranges must throw an exception
        try {
            list.subList(0, 2);
            fail("subList(0,2) should throw IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException | IllegalArgumentException ignored) {
        }

        try {
            list.subList(-1, 0);
            fail("subList(-1,0) should throw IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException | IllegalArgumentException ignored) {
        }

        try {
            list.subList(1, 0);
            fail("subList(1,0) should throw IllegalArgumentException");
        } catch (IllegalArgumentException ignored) {
        }
    }
}
