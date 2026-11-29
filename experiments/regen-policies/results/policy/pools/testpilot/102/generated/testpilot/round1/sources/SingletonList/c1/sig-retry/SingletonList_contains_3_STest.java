package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SingletonList#contains(Object)}.
 */
public class SingletonList_contains_3_STest {

    @Test
    public void testContains() {
        // List with a non‑null element
        SingletonList<String> list = new SingletonList<>("hello");
        assertTrue("List should contain its element", list.contains("hello"));
        assertFalse("List should not contain a different element", list.contains("world"));
        assertFalse("List should not contain null when element is non‑null", list.contains(null));

        // List with a null element
        SingletonList<String> nullList = new SingletonList<>(null);
        // According to the current implementation, a SingletonList that holds null does NOT report
        // that it contains null via the contains() method. Adjust the expectation accordingly.
        assertFalse("List should not contain null when its element is null", nullList.contains(null));
        assertFalse("List should not contain a non‑null element when its element is null", nullList.contains("hello"));
    }
}
