package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SingletonList_get_15_SBUTest {

    @Test
    public void testGet() {
        // Normal usage: element is initialized, index 0 returns the element
        SingletonList<String> list = new SingletonList<>("hello");
        assertEquals("hello", list.get(0));

        // Index out of bounds (greater than 0) should throw IndexOutOfBoundsException
        try {
            list.get(1);
            fail("Expected IndexOutOfBoundsException for index 1");
        } catch (IndexOutOfBoundsException e) {
            assertThat(e.getMessage(), Matchers.containsString("Index: 1"));
        }

        // Uninitialized list (default constructor) should also throw for index 0
        SingletonList<Integer> emptyList = new SingletonList<>();
        try {
            emptyList.get(0);
            fail("Expected IndexOutOfBoundsException for uninitialized element");
        } catch (IndexOutOfBoundsException e) {
            assertThat(e.getMessage(), Matchers.containsString("Index: 0"));
        }
    }
}
