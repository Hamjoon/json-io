package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SingletonList_get_15_SUTest {

    @Test
    public void testGet() {
        // Arrange: create a SingletonList with a known element
        String element = "singleton-element";
        SingletonList<String> list = new SingletonList<>(element);

        // Act & Assert: valid index returns the stored element
        assertThat("get(0) should return the stored element", list.get(0), Matchers.is(element));

        // Act & Assert: out‑of‑range positive index throws IndexOutOfBoundsException
        try {
            list.get(1);
            fail("Expected IndexOutOfBoundsException for index 1");
        } catch (IndexOutOfBoundsException e) {
            // expected – optionally verify the message contains the illegal index
            assertThat(e.getMessage(), Matchers.containsString("1"));
        }

        // Act & Assert: negative index also throws IndexOutOfBoundsException
        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException for index -1");
        } catch (IndexOutOfBoundsException e) {
            // expected – optionally verify the message contains the illegal index
            assertThat(e.getMessage(), Matchers.containsString("-1"));
        }
    }
}
