package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_remove_18_SBTest {

    @Test
    public void testRemove() {
        // Arrange: create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("element");

        // Act & Assert: remove should throw UnsupportedOperationException with the expected message
        try {
            list.remove(0);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            assertEquals("Cannot remove items to SingletonList", e.getMessage());
        }
    }
}
