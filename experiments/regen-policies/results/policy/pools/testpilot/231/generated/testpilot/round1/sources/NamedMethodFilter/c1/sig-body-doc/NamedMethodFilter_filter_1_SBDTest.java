package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedMethodFilter_filter_1_SBDTest {

    @Test
    public void testFilter() {
        // Create a filter that matches String.class and the method name "substring"
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "substring");

        // Positive case – both class and method name match
        assertTrue("Expected filter to accept matching class and method name",
                filter.filter(String.class, "substring"));

        // Negative case – class does not match
        assertFalse("Expected filter to reject when class does not match",
                filter.filter(Integer.class, "substring"));

        // Negative case – method name does not match
        assertFalse("Expected filter to reject when method name does not match",
                filter.filter(String.class, "length"));

        // Null safety – null class argument
        assertFalse("Expected filter to reject null class argument",
                filter.filter(null, "substring"));

        // Null safety – null method name argument
        assertFalse("Expected filter to reject null method name argument",
                filter.filter(String.class, null));
    }
}
