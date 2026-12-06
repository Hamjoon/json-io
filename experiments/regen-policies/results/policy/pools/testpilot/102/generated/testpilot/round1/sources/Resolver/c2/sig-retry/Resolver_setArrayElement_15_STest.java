package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.List;

import static org.junit.Assert.*;

public class Resolver_setArrayElement_15_STest {

    /**
     * Subclass of {@link Resolver} that exposes the protected {@code setArrayElement}
     * method via a public wrapper so it can be exercised from a test.
     *
     * The {@link Resolver} class is abstract and requires an implementation of
     * {@code resolveArray(Type, List)}.  For the purpose of this test we provide a
     * minimal stub implementation that simply returns {@code null}.  The method
     * is never invoked by the test, so the stub is sufficient.
     */
    private static class TestResolver extends Resolver {
        public void setArrayElementPublic(Object array, int index, Object element) {
            // Call the protected method defined in Resolver
            setArrayElement(array, index, element);
        }

        @Override
        public Object resolveArray(Type type, List<Object> list) {
            // Stub implementation – not needed for the current test scenario.
            return null;
        }
    }

    @Test
    public void testSetArrayElement() {
        TestResolver resolver = new TestResolver();

        // Test with a primitive int array
        int[] intArray = new int[3];
        resolver.setArrayElementPublic(intArray, 1, 42);
        assertEquals("Element at index 1 should be set to 42", 42, intArray[1]);

        // Test with an object array (String[])
        String[] strArray = new String[2];
        resolver.setArrayElementPublic(strArray, 0, "hello");
        assertEquals("Element at index 0 should be set to \"hello\"", "hello", strArray[0]);

        // Verify that other positions remain unchanged (default values)
        assertEquals("Unmodified int element should remain default 0", 0, intArray[0]);
        assertNull("Unmodified String element should remain null", strArray[1]);
    }
}
