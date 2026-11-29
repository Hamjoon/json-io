package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_remove_18_STest {

    @Test
    public void testRemove() {
        // Arrange: create a SingletonList with a single element
        String element = "singleton";
        SingletonList<String> list = new SingletonList<>(element);

        // Pre‑condition checks
        assertEquals("List should contain exactly one element before removal", 1, list.size());
        assertEquals("Element at index 0 should be the one we added", element, list.get(0));

        // Act: remove the element at index 0
        String removed = list.remove(0);

        // Assert: remove returns the correct element and the list becomes empty
        assertEquals("Removed element should be the original element", element, removed);
        assertEquals("List should be empty after removal", 0, list.size());

        // Assert: further access should fail with IndexOutOfBoundsException
        try {
            list.get(0);
            fail("Expected IndexOutOfBoundsException when accessing element after removal");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }

        // Assert: removing again should also fail with IndexOutOfBoundsException
        try {
            list.remove(0);
            fail("Expected IndexOutOfBoundsException when removing from an empty SingletonList");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }
    }
}
