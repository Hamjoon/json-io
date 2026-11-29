package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ResolverImpl;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_setArrayElement_15_STest {

    @Test
    public void testSetArrayElement() {
        // Use the concrete implementation of Resolver
        Resolver resolver = new ResolverImpl();

        // Test with a primitive int array
        int[] intArray = new int[3];
        resolver.setArrayElement(intArray, 1, 42);
        assertEquals("Element at index 1 should be set to 42", 42, intArray[1]);

        // Test with an object array
        String[] strArray = new String[2];
        resolver.setArrayElement(strArray, 0, "hello");
        assertEquals("Element at index 0 should be set to \"hello\"", "hello", strArray[0]);

        // Verify that an out‑of‑bounds index throws the correct exception
        try {
            resolver.setArrayElement(intArray, 5, 99);
            fail("Expected ArrayIndexOutOfBoundsException for index 5");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }
    }
}
