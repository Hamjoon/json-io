package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.List;

import static org.junit.Assert.*;

public class Resolver_setArrayElement_15_STest {

    // Subclass that makes the protected method accessible for testing
    private static class TestResolver extends Resolver {
        // Implement the abstract method required by Resolver
        @Override
        public Object resolveArray(Type type, List<Object> list) {
            // For the purpose of this test we don't need any special resolution logic.
            // Returning null is sufficient because the method under test (setArrayElement)
            // does not depend on the result of resolveArray.
            return null;
        }

        // Expose the protected setArrayElement method for the test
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
