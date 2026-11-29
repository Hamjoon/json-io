package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link SingletonList#add(Object)}.
 */
public class SingletonList_add_7_STest {

    @Test
    public void testAddThrowsUnsupportedOperationException() {
        // Create an empty SingletonList
        SingletonList<String> list = new SingletonList<>();

        // Attempt to add an element – should throw UnsupportedOperationException
        try {
            list.add("first");
            fail("Expected UnsupportedOperationException to be thrown when adding to SingletonList");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }

        // Verify that the list is still empty
        assertEquals("List size should remain 0 after failed add", 0, list.size());
        assertFalse("List should not contain any element after failed add", list.contains("first"));
    }
}
