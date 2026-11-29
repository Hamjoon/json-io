package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_size_1_STest {

    @Test
    public void testSize() {
        // Arrange: create a SingletonSet containing a single element
        SingletonSet<String> set = new SingletonSet<>("singleton-element");

        // Act: retrieve the size
        int size = set.size();

        // Assert: size must be exactly 1
        assertEquals("SingletonSet should report size 1", 1, size);
    }
}
