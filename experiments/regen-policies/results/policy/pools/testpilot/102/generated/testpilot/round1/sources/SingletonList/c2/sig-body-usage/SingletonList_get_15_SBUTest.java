package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SingletonList#get(int)}.
 */
public class SingletonList_get_15_SBUTest {

    @Test
    public void testGet() {
        // Normal usage – a list with a single element should return it for index 0
        SingletonList<String> list = new SingletonList<>("hello");
        assertEquals("hello", list.get(0));

        // Accessing any index other than 0 must throw IndexOutOfBoundsException
        try {
            list.get(1);
            fail("Expected IndexOutOfBoundsException for index 1");
        } catch (IndexOutOfBoundsException e) {
            assertThat(e.getMessage(), Matchers.containsString("Index: 1"));
        }

        // A freshly‑created SingletonList (no element supplied) should also reject index 0
        // because its internal element is UNINITIALIZED.
        SingletonList<Object> empty = new SingletonList<>();
        try {
            empty.get(0);
            fail("Expected IndexOutOfBoundsException for uninitialized element");
        } catch (IndexOutOfBoundsException e) {
            assertThat(e.getMessage(), Matchers.containsString("Index: 0"));
        }
    }
}
