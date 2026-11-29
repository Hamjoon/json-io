package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SingletonList_set_16_SBTest {

    @Test
    public void testSet() {
        // Create a SingletonList with an initial element
        SingletonList<String> list = new SingletonList<>("first");

        // Verify that setting the element at index 0 returns the old element
        String old = list.set(0, "second");
        assertEquals("The old element should be returned", "first", old);
        // Verify that the element was actually replaced
        assertEquals("The new element should be stored at index 0", "second", list.get(0));

        // Verify that attempting to set an element at any index other than 0 throws
        try {
            list.set(1, "third");
            fail("Expected IndexOutOfBoundsException for index 1");
        } catch (IndexOutOfBoundsException e) {
            assertThat(e.getMessage(), Matchers.containsString("Index: 1"));
        }

        // Also test a negative index
        try {
            list.set(-5, "negative");
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            assertThat(e.getMessage(), Matchers.containsString("Index: -5"));
        }
    }
}
