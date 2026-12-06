package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_remove_18_STest {

    @Test
    public void testRemoveUnsupported() {
        // Arrange: create a SingletonList with a single element
        String element = "singleton";
        SingletonList<String> list = new SingletonList<>(element);

        // Pre‑condition checks
        assertEquals("List should contain exactly one element before removal", 1, list.size());
        assertEquals("Element at index 0 should be the one we added", element, list.get(0));

        // Act & Assert: removal is not supported and should throw UnsupportedOperationException
        try {
            list.remove(0);
            fail("Expected UnsupportedOperationException when attempting to remove from SingletonList");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // Verify that the list is unchanged after the failed removal attempt
        assertEquals("List should still contain exactly one element after failed removal", 1, list.size());
        assertEquals("Element at index 0 should remain unchanged", element, list.get(0));

        // Additional check: removing with an out‑of‑range index should also throw UnsupportedOperationException
        try {
            list.remove(1);
            fail("Expected UnsupportedOperationException when attempting to remove with an invalid index");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
    }
}
