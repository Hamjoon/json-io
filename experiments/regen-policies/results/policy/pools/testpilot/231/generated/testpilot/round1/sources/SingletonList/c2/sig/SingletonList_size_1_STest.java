package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_size_1_STest {

    @Test
    public void testSize() {
        // Arrange: create a SingletonList with a single element
        String element = "testElement";
        SingletonList<String> singletonList = new SingletonList<>(element);

        // Act: retrieve the size
        int size = singletonList.size();

        // Assert: size should be exactly 1
        assertEquals("SingletonList should report size of 1", 1, size);
    }
}
