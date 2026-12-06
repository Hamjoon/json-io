package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SingletonList#add(Object)}.
 */
public class SingletonList_add_7_STest {

    @Test
    public void testAdd() {
        // Create an empty SingletonList
        SingletonList<String> list = new SingletonList<>();

        // First add should succeed
        boolean firstAddResult = list.add("first");
        assertTrue("First add should return true", firstAddResult);
        assertEquals("List size should be 1 after first add", 1, list.size());
        assertEquals("Element at index 0 should be the first value added", "first", list.get(0));

        // Second add should be rejected (SingletonList can hold only one element)
        boolean secondAddResult = list.add("second");
        assertFalse("Second add should return false", secondAddResult);
        assertEquals("List size should remain 1 after rejected add", 1, list.size());
        assertEquals("Element at index 0 should remain unchanged after rejected add", "first", list.get(0));

        // Verify that the list still reports contains correctly
        assertTrue("List should contain the originally added element", list.contains("first"));
        assertFalse("List should not contain the second element", list.contains("second"));
    }
}
