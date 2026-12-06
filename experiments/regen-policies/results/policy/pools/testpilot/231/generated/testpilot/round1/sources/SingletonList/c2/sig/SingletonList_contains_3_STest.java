package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SingletonList_contains_3_STest {

    @Test
    public void testContains() {
        // Normal non‑null element
        SingletonList<String> list = new SingletonList<>("hello");
        assertTrue("List should contain its element", list.contains("hello"));
        assertFalse("List should not contain a different element", list.contains("world"));
        assertFalse("List should not contain null when element is non‑null", list.contains(null));

        // Null element
        SingletonList<Object> nullList = new SingletonList<>(null);
        assertTrue("List should contain null when its element is null", nullList.contains(null));
        assertFalse("List should not contain any non‑null element when its element is null", nullList.contains("anything"));
    }
}
