package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_size_1_STest {

    @Test
    public void testSize() {
        // Arrange: create a SingletonList with a single element
        String element = "singleton-element";
        SingletonList<String> list = new SingletonList<>(element);

        // Act & Assert: size() should always return 1
        assertEquals("SingletonList should report size 1", 1, list.size());

        // Additional sanity check: the element is accessible and size remains 1
        assertEquals("The stored element should be retrievable", element, list.get(0));
        assertEquals("Size should still be 1 after get()", 1, list.size());
    }
}
