package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.NamedMethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedMethodFilter_filter_1_STest {

    @Test
    public void testFilter() {
        // The NamedMethodFilter is expected to accept a method name in its constructor
        // and then return true only for methods that exactly match that name.
        // Create a filter that matches the method name "toString".
        // The constructor requires a Class<?> argument; Object.class is suitable for a generic filter.
        NamedMethodFilter filter = new NamedMethodFilter(Object.class, "toString");

        // Positive case: the method name matches the filter's name.
        assertTrue("Filter should accept matching method name on Object class",
                filter.filter(Object.class, "toString"));

        // Positive case on a subclass: the filter should work regardless of the class.
        assertTrue("Filter should accept matching method name on String class",
                filter.filter(String.class, "toString"));

        // Negative case: a different method name should be rejected.
        assertFalse("Filter should reject non‑matching method name on Object class",
                filter.filter(Object.class, "hashCode"));

        // Negative case: null method name should be safely rejected (not throw).
        // The contract of NamedMethodFilter is to return false for null method names.
        assertFalse("Filter should reject null method name",
                filter.filter(Object.class, null));

        // Edge case: empty string should be rejected unless the filter was created with an empty name.
        assertFalse("Filter should reject empty method name when filter name is non‑empty",
                filter.filter(Object.class, ""));
    }
}
