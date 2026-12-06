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
        SingletonList<String> list = new SingletonList<>("foo");
        assertTrue("List should contain its single element", list.contains("foo"));
        assertFalse("List should not contain a different element", list.contains("bar"));

        // Null element handling
        SingletonList<Object> nullList = new SingletonList<>(null);
        assertTrue("List should contain null when its element is null", nullList.contains(null));
        assertFalse("List should not contain a non‑null element when its element is null", nullList.contains("anything"));
    }
}
