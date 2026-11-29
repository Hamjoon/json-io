package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedMethodFilter_filter_1_SBTest {

    @Test
    public void testFilter() {
        // Arrange: create a NamedMethodFilter that matches String.class and method name "substring"
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "substring");

        // Act & Assert: matching class and method name should return true
        assertTrue("Filter should match the exact class and method name",
                filter.filter(String.class, "substring"));

        // Act & Assert: different class should return false even if method name matches
        assertFalse("Filter should not match a different class",
                filter.filter(Integer.class, "substring"));

        // Act & Assert: same class but different method name should return false
        assertFalse("Filter should not match a different method name",
                filter.filter(String.class, "length"));
    }
}
