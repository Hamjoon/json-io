package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedMethodFilter_filter_1_SBTest {

    @Test
    public void testFilter() {
        // Create a filter that matches java.lang.String class and method name "length"
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "length");

        // Positive case: both class and method name match
        assertTrue("Filter should return true for matching class and method name",
                filter.filter(String.class, "length"));

        // Negative case 1: class does not match
        assertFalse("Filter should return false when class does not match",
                filter.filter(Integer.class, "length"));

        // Negative case 2: method name does not match
        assertFalse("Filter should return false when method name does not match",
                filter.filter(String.class, "substring"));

        // Negative case 3: class is null
        assertFalse("Filter should return false when class is null",
                filter.filter(null, "length"));

        // Negative case 4: method name is null
        assertFalse("Filter should return false when method name is null",
                filter.filter(String.class, null));
    }
}
