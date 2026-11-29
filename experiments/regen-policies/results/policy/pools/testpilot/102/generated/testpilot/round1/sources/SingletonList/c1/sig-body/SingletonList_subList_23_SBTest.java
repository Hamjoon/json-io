package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;
import java.util.ArrayList;

public class SingletonList_subList_23_SBTest {

    @Test
    public void testSubList() {
        // Create a SingletonList with a known element
        SingletonList<String> list = new SingletonList<>("foo");

        // subList(0,0) should return an empty ArrayList
        List<String> empty = list.subList(0, 0);
        assertTrue("Expected empty list", empty.isEmpty());
        assertTrue("Expected an ArrayList implementation", empty instanceof ArrayList);

        // subList(0,1) should return a singleton list containing the original element
        List<String> singleton = list.subList(0, 1);
        assertEquals("Singleton list should contain exactly one element", 1, singleton.size());
        assertEquals("Element should match the original", "foo", singleton.get(0));
        assertNotSame("Returned list should not be the original SingletonList instance", list, singleton);

        // Invalid ranges must throw IndexOutOfBoundsException
        try {
            list.subList(1, 1);
            fail("Expected IndexOutOfBoundsException for fromIndex=1, toIndex=1");
        } catch (IndexOutOfBoundsException e) {
            assertThat(e.getMessage(), Matchers.containsString("fromIndex: 1"));
        }

        try {
            list.subList(0, 2);
            fail("Expected IndexOutOfBoundsException for fromIndex=0, toIndex=2");
        } catch (IndexOutOfBoundsException e) {
            assertThat(e.getMessage(), Matchers.containsString("toIndex: 2"));
        }
    }
}
