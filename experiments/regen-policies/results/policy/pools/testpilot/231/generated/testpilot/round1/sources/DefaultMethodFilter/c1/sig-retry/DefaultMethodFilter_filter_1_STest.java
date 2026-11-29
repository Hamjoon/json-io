package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import static org.junit.Assert.*;

public class DefaultMethodFilter_filter_1_STest {

    @Test
    public void testFilter() {
        MethodFilter filter = new DefaultMethodFilter();

        // Methods that should be filtered (i.e., filter returns true)
        // The DefaultMethodFilter only filters synthetic methods and any method name that contains a '$'.
        assertTrue("Synthetic method names should be filtered", filter.filter(Object.class, "access$0"));
        assertTrue("Any method containing a '$' should be filtered", filter.filter(Object.class, "some$method"));

        // Methods that should NOT be filtered (i.e., filter returns false)
        // Object class methods are *not* filtered by the default implementation.
        assertFalse("Object.getClass() should NOT be filtered", filter.filter(Object.class, "getClass"));
        assertFalse("Object.hashCode() should NOT be filtered", filter.filter(Object.class, "hashCode"));
        assertFalse("Object.toString() should NOT be filtered", filter.filter(Object.class, "toString"));
        assertFalse("Object.wait() should NOT be filtered", filter.filter(Object.class, "wait"));
        assertFalse("Object.notify() should NOT be filtered", filter.filter(Object.class, "notify"));
        assertFalse("Object.notifyAll() should NOT be filtered", filter.filter(Object.class, "notifyAll"));

        // Regular methods from other classes should also not be filtered
        assertFalse("String.length() should NOT be filtered", filter.filter(String.class, "length"));
        assertFalse("String.charAt(int) should NOT be filtered", filter.filter(String.class, "charAt"));
        assertFalse("Custom class method should NOT be filtered", filter.filter(Custom.class, "customMethod"));
    }

    // Simple custom class used for a positive (non‑filtered) case
    private static class Custom {
        public void customMethod() {
            // no‑op
        }
    }
}
