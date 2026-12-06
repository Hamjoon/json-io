package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SingletonList_set_16_SBTest {

    @Test
    public void testSet() {
        // Create a SingletonList with an initial element.
        SingletonList<String> list = new SingletonList<>("first");

        // Verify that setting the element at index 0 returns the old element
        // and updates the stored element.
        String oldElement = list.set(0, "second");
        assertEquals("first", oldElement);
        assertEquals("second", list.get(0));

        // Verify that attempting to set an element at any index other than 0
        // throws an IndexOutOfBoundsException with the expected message.
        try {
            list.set(1, "third");
            fail("Expected IndexOutOfBoundsException for index 1");
        } catch (IndexOutOfBoundsException e) {
            assertThat(e.getMessage(), Matchers.containsString("Index: 1"));
        }
    }
}
