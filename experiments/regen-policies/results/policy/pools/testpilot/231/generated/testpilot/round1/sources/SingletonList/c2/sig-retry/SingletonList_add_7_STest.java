package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_add_7_STest {

    @Test
    public void testAddIsUnsupported() {
        // Create an empty SingletonList
        SingletonList<String> list = new SingletonList<>();

        // Verify it starts empty
        assertTrue("List should be empty initially", list.isEmpty());
        assertEquals("Initial size should be 0", 0, list.size());

        // Adding any element must fail – SingletonList does not support add()
        try {
            list.add("first");
            fail("Adding an element should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // Expected exception – test passes
        }

        // Ensure the list is still empty after the failed add
        assertTrue("List should remain empty after failed add", list.isEmpty());
        assertEquals("Size should remain 0 after failed add", 0, list.size());
    }
}
