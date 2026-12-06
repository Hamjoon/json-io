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

        // Verify that setting index 0 returns the old element and replaces it
        String old = list.set(0, "second");
        assertEquals("The returned old element should be the original one", "first", old);
        assertEquals("The element at index 0 should now be the new value", "second", list.get(0));

        // Verify that attempting to set any index other than 0 throws IndexOutOfBoundsException
        try {
            list.set(1, "third");
            fail("Expected IndexOutOfBoundsException for index 1");
        } catch (IndexOutOfBoundsException ex) {
            assertThat(ex.getMessage(), Matchers.containsString("Index: 1"));
        }

        // Also test a negative index to ensure the same exception path
        try {
            list.set(-5, "fourth");
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException ex) {
            assertThat(ex.getMessage(), Matchers.containsString("Index: -5"));
        }
    }
}
