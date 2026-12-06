package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.List;
import java.util.Collections;

public class SingletonList_subList_23_SBTest {

    @Test
    public void testSubList() {
        // Create a SingletonList containing a single element.
        SingletonList<String> list = new SingletonList<>("foo");

        // subList(0,0) should return an empty list.
        List<String> empty = list.subList(0, 0);
        assertTrue("Expected empty sublist for (0,0)", empty.isEmpty());

        // subList(0,1) should return a list containing the sole element.
        List<String> singleton = list.subList(0, 1);
        assertEquals("Expected sublist size 1 for (0,1)", 1, singleton.size());
        assertEquals("Expected element 'foo' in sublist", "foo", singleton.get(0));
        assertEquals("Sublist should be equal to Collections.singletonList", 
                     Collections.singletonList("foo"), singleton);

        // Any other range should throw IndexOutOfBoundsException.
        try {
            list.subList(1, 1);
            fail("Expected IndexOutOfBoundsException for subList(1,1)");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        try {
            list.subList(0, 2);
            fail("Expected IndexOutOfBoundsException for subList(0,2)");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }
    }
}
