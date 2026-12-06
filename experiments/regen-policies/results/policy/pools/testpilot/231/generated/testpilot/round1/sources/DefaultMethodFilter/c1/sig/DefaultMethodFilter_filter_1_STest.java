package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import static org.junit.Assert.*;

public class DefaultMethodFilter_filter_1_STest {

    @Test
    public void testFilter() {
        MethodFilter filter = new DefaultMethodFilter();

        // Methods that should be filtered (i.e., filter returns true)
        assertTrue("Object.getClass() should be filtered", filter.filter(Object.class, "getClass"));
        assertTrue("Object.hashCode() should be filtered", filter.filter(Object.class, "hashCode"));
        assertTrue("Object.toString() should be filtered", filter.filter(Object.class, "toString"));
        assertTrue("Object.wait() should be filtered", filter.filter(Object.class, "wait"));
        assertTrue("Object.notify() should be filtered", filter.filter(Object.class, "notify"));
        assertTrue("Object.notifyAll() should be filtered", filter.filter(Object.class, "notifyAll"));
        assertTrue("Synthetic method names should be filtered", filter.filter(Object.class, "access$0"));
        assertTrue("Any method containing a '$' should be filtered", filter.filter(Object.class, "some$method"));

        // Methods that should NOT be filtered (i.e., filter returns false)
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
