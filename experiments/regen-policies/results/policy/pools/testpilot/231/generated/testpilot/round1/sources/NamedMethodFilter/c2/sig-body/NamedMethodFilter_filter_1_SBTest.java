package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedMethodFilter_filter_1_SBTest {

    @Test
    public void testFilter() {
        // Arrange: create a filter that matches String.class and the method name "substring"
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "substring");

        // Act & Assert: matching class and method name should return true
        assertTrue("Filter should accept matching class and method name",
                filter.filter(String.class, "substring"));

        // Act & Assert: non‑matching class should return false
        assertFalse("Filter should reject a different class even if method name matches",
                filter.filter(Integer.class, "substring"));

        // Act & Assert: non‑matching method name should return false
        assertFalse("Filter should reject a different method name even if class matches",
                filter.filter(String.class, "charAt"));

        // Act & Assert: null class should return false
        assertFalse("Filter should reject null class argument",
                filter.filter(null, "substring"));

        // Act & Assert: null method name should return false
        assertFalse("Filter should reject null method name argument",
                filter.filter(String.class, null));

        // Act & Assert: both arguments null should also return false
        assertFalse("Filter should reject both arguments null",
                filter.filter(null, null));
    }
}
