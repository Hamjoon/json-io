package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_size_1_STest {

    @Test
    public void testSize() {
        // Arrange: create a SingletonList with a sample element
        String element = "sample";
        SingletonList<String> list = new SingletonList<>(element);

        // Act: retrieve the size
        int size = list.size();

        // Assert: size should be exactly 1 for a singleton list
        assertEquals("SingletonList should report size 1", 1, size);
    }
}
