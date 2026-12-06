package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Arrays;

public class SingletonList_addAll_11_STest {

    @Test
    public void testAddAll() {
        // Create a SingletonList containing a single element
        SingletonList<String> list = new SingletonList<>("one");

        // Collection to attempt to add
        Collection<String> toAdd = Arrays.asList("two", "three");

        // The list is immutable – addAll should throw UnsupportedOperationException
        try {
            list.addAll(0, toAdd);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // Verify that the original list is unchanged
        assertEquals("List size should remain 1", 1, list.size());
        assertEquals("Original element must remain unchanged", "one", list.get(0));
    }
}
