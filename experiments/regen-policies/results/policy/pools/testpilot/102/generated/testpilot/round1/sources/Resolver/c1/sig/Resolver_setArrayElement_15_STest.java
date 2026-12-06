package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_setArrayElement_15_STest {

    // Subclass that makes the protected method accessible for testing
    private static class TestResolver extends Resolver {
        public void publicSetArrayElement(Object array, int index, Object element) {
            super.setArrayElement(array, index, element);
        }
    }

    @Test
    public void testSetArrayElement() {
        TestResolver resolver = new TestResolver();

        // Test with a primitive int array
        int[] intArray = new int[3];
        resolver.publicSetArrayElement(intArray, 1, 42);
        assertEquals("Element at index 1 should be set to 42", 42, intArray[1]);

        // Test with an object array
        String[] strArray = new String[2];
        resolver.publicSetArrayElement(strArray, 0, "hello");
        assertEquals("Element at index 0 should be set to \"hello\"", "hello", strArray[0]);

        // Verify that other positions remain unchanged (default values)
        assertEquals("Unmodified int element should remain default 0", 0, intArray[0]);
        assertNull("Unmodified object element should remain null", strArray[1]);
    }
}
