package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedMethodFilter_filter_1_SBTest {

    @Test
    public void testFilter() {
        // Arrange: create a filter that matches java.lang.String class and method "substring"
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "substring");

        // Act & Assert: matching class and method name should return true
        assertTrue("Filter should accept matching class and method name",
                filter.filter(String.class, "substring"));

        // Different class, same method name -> false
        assertFalse("Filter should reject different class even if method name matches",
                filter.filter(Integer.class, "substring"));

        // Same class, different method name -> false
        assertFalse("Filter should reject same class with different method name",
                filter.filter(String.class, "charAt"));

        // Both class and method name differ -> false
        assertFalse("Filter should reject when both class and method name differ",
                filter.filter(Integer.class, "intValue"));
    }
}
