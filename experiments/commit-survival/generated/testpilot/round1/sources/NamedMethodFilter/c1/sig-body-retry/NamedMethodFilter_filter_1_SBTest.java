package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.util.io.reflect.filters.NamedMethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedMethodFilter_filter_1_SBTest {

    // Simple dummy class used for testing
    private static class Dummy {
        public void foo() {}
    }

    @Test
    public void testFilter() {
        // Create a filter that matches Dummy.class and the method name "foo"
        NamedMethodFilter filter = new NamedMethodFilter(Dummy.class, "foo");

        // Positive case: both class and method name match
        assertTrue("Filter should return true when both class and method name match",
                filter.filter(Dummy.class, "foo"));

        // Negative case 1: class matches but method name does not
        assertFalse("Filter should return false when method name does not match",
                filter.filter(Dummy.class, "bar"));

        // Negative case 2: method name matches but class does not
        assertFalse("Filter should return false when class does not match",
                filter.filter(String.class, "foo"));

        // Negative case 3: neither class nor method name match
        assertFalse("Filter should return false when neither class nor method name match",
                filter.filter(String.class, "bar"));
    }
}
