package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_size_1_STest {

    @Test
    public void testSize() {
        // Create a SingletonSet containing a single element.
        SingletonSet<String> set = new SingletonSet<>("test-element");
        // Verify that size() reports exactly one element.
        assertEquals(1, set.size());
    }
}
