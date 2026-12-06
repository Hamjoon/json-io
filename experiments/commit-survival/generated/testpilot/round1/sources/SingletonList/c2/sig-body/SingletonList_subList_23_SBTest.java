package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

public class SingletonList_subList_23_SBTest {

    @Test
    public void testSubList() {
        // Create a SingletonList with a known element
        SingletonList<String> list = new SingletonList<>("foo");

        // subList(0,0) should return an empty list
        List<String> empty = list.subList(0, 0);
        assertTrue("Expected empty sublist for (0,0)", empty.isEmpty());

        // subList(0,1) should return a list containing the single element
        List<String> singleton = list.subList(0, 1);
        assertEquals("Expected sublist size of 1 for (0,1)", 1, singleton.size());
        assertEquals("Expected element 'foo' in sublist", "foo", singleton.get(0));

        // subList with invalid indices should throw IndexOutOfBoundsException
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
